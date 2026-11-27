package br.edu.cesmac.apoio.assistiva;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.cadastro.Aluno;
import br.edu.cesmac.apoio.cadastro.AlunoRepository;
import br.edu.cesmac.apoio.cadastro.Responsavel;
import br.edu.cesmac.apoio.cadastro.ResponsavelRepository;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreferenciaAssistivaService {

    private final PreferenciaAssistivaRepository preferenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final ResponsavelRepository responsavelRepository;
    private final AuditoriaService auditoriaService;

    public PreferenciaAssistivaService(
            PreferenciaAssistivaRepository preferenciaRepository,
            UsuarioRepository usuarioRepository,
            AlunoRepository alunoRepository,
            ResponsavelRepository responsavelRepository,
            AuditoriaService auditoriaService
    ) {
        this.preferenciaRepository = preferenciaRepository;
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.responsavelRepository = responsavelRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public PreferenciaAssistivaDTO obterPreferencias(String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        Optional<Aluno> alunoOpt = resolverAluno(usuario);
        if (alunoOpt.isEmpty()) {
            return PreferenciaAssistivaDTO.padrao(null);
        }
        Aluno aluno = alunoOpt.get();
        return preferenciaRepository.findByAlunoId(aluno.getId())
                .map(PreferenciaAssistivaDTO::fromEntity)
                .orElseGet(() -> PreferenciaAssistivaDTO.padrao(aluno.getId()));
    }

    @Transactional
    public PreferenciaAssistivaDTO salvarPreferencias(String emailUsuario, PreferenciaAssistivaDTO dto) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
        Aluno aluno = resolverAluno(usuario)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nenhum aluno vinculado encontrado para salvar preferências assistivas."));

        PreferenciaAssistiva pref = preferenciaRepository.findByAlunoId(aluno.getId())
                .orElseGet(() -> new PreferenciaAssistiva(aluno));

        pref.setAltoContraste(dto.altoContraste());
        pref.setFonteEspacamento(dto.fonteEspacamento());
        pref.setLeitorTextoVoz(dto.leitorTextoVoz());
        pref.setSuporteVisualCalculadora(dto.suporteVisualCalculadora());

        PreferenciaAssistiva salva = preferenciaRepository.save(pref);
        auditoriaService.registrar(
                "PREFERENCIA_ASSISTIVA",
                salva.getId(),
                "UPDATE",
                "Preferências de acessibilidade atualizadas (contraste=" + salva.isAltoContraste()
                        + ", fonte=" + salva.getFonteEspacamento() + ").",
                usuario.getId()
        );
        return PreferenciaAssistivaDTO.fromEntity(salva);
    }

    private Optional<Aluno> resolverAluno(Usuario usuario) {
        if (usuario.getPerfil() == PerfilUsuario.CRIANCA) {
            return alunoRepository.findByUsuarioId(usuario.getId());
        }
        if (usuario.getPerfil() == PerfilUsuario.PAIS) {
            Optional<Responsavel> resp = responsavelRepository.findByUsuarioId(usuario.getId());
            if (resp.isPresent()) {
                List<Aluno> alunos = alunoRepository.findByResponsavelId(resp.get().getId());
                if (!alunos.isEmpty()) {
                    return Optional.of(alunos.get(0));
                }
            }
        }
        return Optional.empty();
    }
}
