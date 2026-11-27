package br.edu.cesmac.apoio.conteudo;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConteudoService {

    private final ConteudoAdaptadoRepository conteudoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public ConteudoService(
            ConteudoAdaptadoRepository conteudoRepository,
            UsuarioRepository usuarioRepository,
            AuditoriaService auditoriaService
    ) {
        this.conteudoRepository = conteudoRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<ConteudoResponseDTO> listarAtivos(Short foco, Short tipoMidia) {
        return conteudoRepository.findByStatusOrderByAtualizadoEmDesc((short) 1).stream()
                .filter(c -> foco == null || c.getFocoConteudo().equals(foco))
                .filter(c -> tipoMidia == null || c.getTipoMidia().equals(tipoMidia))
                .map(ConteudoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConteudoResponseDTO> listarTodos() {
        return conteudoRepository.findAllByOrderByAtualizadoEmDesc().stream()
                .map(ConteudoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConteudoResponseDTO buscarPorId(Long id) {
        ConteudoAdaptado conteudo = conteudoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Material adaptado não encontrado."));
        return ConteudoResponseDTO.fromEntity(conteudo);
    }

    @Transactional
    public ConteudoResponseDTO criar(ConteudoRequestDTO dto, String emailAutor) {
        Long autorId = resolverUsuarioId(emailAutor);
        ConteudoAdaptado salvo = conteudoRepository.save(new ConteudoAdaptado(
                dto.titulo().trim(),
                dto.tipoMidia(),
                dto.focoConteudo(),
                dto.recursoReproducao().trim(),
                dto.componenteAssistivoVinculado() != null ? dto.componenteAssistivoVinculado().trim() : null,
                dto.status() != null ? dto.status() : (short) 1
        ));

        auditoriaService.registrar(
                "CONTEUDO_ADAPTADO",
                salvo.getId(),
                "CREATE",
                "Material adaptado criado no catálogo (status=" + salvo.getStatus() + ").",
                autorId
        );
        return ConteudoResponseDTO.fromEntity(salvo);
    }

    @Transactional
    public ConteudoResponseDTO atualizar(Long id, ConteudoRequestDTO dto, String emailAutor) {
        Long autorId = resolverUsuarioId(emailAutor);
        ConteudoAdaptado conteudo = conteudoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Material adaptado não encontrado."));

        conteudo.setTitulo(dto.titulo().trim());
        conteudo.setTipoMidia(dto.tipoMidia());
        conteudo.setFocoConteudo(dto.focoConteudo());
        conteudo.setRecursoReproducao(dto.recursoReproducao().trim());
        conteudo.setComponenteAssistivoVinculado(
                dto.componenteAssistivoVinculado() != null ? dto.componenteAssistivoVinculado().trim() : null
        );
        if (dto.status() != null) {
            conteudo.setStatus(dto.status());
        }

        ConteudoAdaptado salvo = conteudoRepository.save(conteudo);
        auditoriaService.registrar(
                "CONTEUDO_ADAPTADO",
                salvo.getId(),
                "UPDATE",
                "Material adaptado atualizado (status=" + salvo.getStatus() + ").",
                autorId
        );
        return ConteudoResponseDTO.fromEntity(salvo);
    }

    private Long resolverUsuarioId(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .map(Usuario::getId)
                .orElse(null);
    }
}
