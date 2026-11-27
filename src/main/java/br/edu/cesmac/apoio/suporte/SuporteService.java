package br.edu.cesmac.apoio.suporte;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.cadastro.Aluno;
import br.edu.cesmac.apoio.cadastro.AlunoRepository;
import br.edu.cesmac.apoio.cadastro.Profissional;
import br.edu.cesmac.apoio.cadastro.ProfissionalRepository;
import br.edu.cesmac.apoio.cadastro.Responsavel;
import br.edu.cesmac.apoio.cadastro.ResponsavelRepository;
import br.edu.cesmac.apoio.comum.AcessoNegadoPerfilException;
import br.edu.cesmac.apoio.comum.ArmazenamentoPrivadoService;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import br.edu.cesmac.apoio.comum.RegraNegocioException;
import java.util.List;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SuporteService {

    private final ChamadoSuporteRepository chamadoRepository;
    private final MensagemSuporteRepository mensagemRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final ResponsavelRepository responsavelRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ArmazenamentoPrivadoService armazenamentoService;
    private final AuditoriaService auditoriaService;

    public SuporteService(
            ChamadoSuporteRepository chamadoRepository,
            MensagemSuporteRepository mensagemRepository,
            UsuarioRepository usuarioRepository,
            AlunoRepository alunoRepository,
            ResponsavelRepository responsavelRepository,
            ProfissionalRepository profissionalRepository,
            ArmazenamentoPrivadoService armazenamentoService,
            AuditoriaService auditoriaService
    ) {
        this.chamadoRepository = chamadoRepository;
        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.responsavelRepository = responsavelRepository;
        this.profissionalRepository = profissionalRepository;
        this.armazenamentoService = armazenamentoService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> listarChamados(String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);

        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            return chamadoRepository.findAllByOrderByAtualizadoEmDesc().stream()
                    .map(ChamadoResponseDTO::fromEntity)
                    .toList();
        }
        if (usuario.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR) {
            Profissional prof = profissionalRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Perfil profissional não localizado."));
            return chamadoRepository.findAllByOrderByAtualizadoEmDesc().stream()
                    .filter(c -> pertenceAoProfissional(c, prof))
                    .map(ChamadoResponseDTO::fromEntity)
                    .toList();
        }
        if (usuario.getPerfil() == PerfilUsuario.PAIS) {
            List<Long> alunosIds = buscarAlunosDoResponsavel(usuario.getId()).stream()
                    .map(Aluno::getId)
                    .toList();
            if (alunosIds.isEmpty()) {
                return chamadoRepository.findByRemetenteUsuarioIdOrderByAtualizadoEmDesc(usuario.getId()).stream()
                        .map(ChamadoResponseDTO::fromEntity)
                        .toList();
            }
            return chamadoRepository.findByAlunoIdInOrderByAtualizadoEmDesc(alunosIds).stream()
                    .map(ChamadoResponseDTO::fromEntity)
                    .toList();
        }
        return chamadoRepository.findByRemetenteUsuarioIdOrderByAtualizadoEmDesc(usuario.getId()).stream()
                .map(ChamadoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public ChamadoResponseDTO criarChamado(String emailUsuario, NovoChamadoRequestDTO dto) {
        Usuario usuario = buscarUsuario(emailUsuario);
        Aluno aluno = resolverAlunoParaChamado(usuario, dto.alunoId());

        ChamadoSuporte chamado = chamadoRepository.save(new ChamadoSuporte(
                usuario,
                aluno,
                dto.especialidadeAlvo(),
                dto.assunto().trim()
        ));

        mensagemRepository.save(new MensagemSuporte(
                chamado,
                usuario,
                dto.mensagemInicial().trim(),
                null
        ));

        auditoriaService.registrar(
                "CHAMADO_SUPORTE",
                chamado.getId(),
                "CREATE",
                "Chamado confidencial aberto (especialidade=" + chamado.getEspecialidadeAlvo() + ").",
                usuario.getId()
        );
        return ChamadoResponseDTO.fromEntity(chamado);
    }

    @Transactional(readOnly = true)
    public List<MensagemSuporteResponseDTO> listarMensagens(Long chamadoId, String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);
        ChamadoSuporte chamado = buscarChamadoAutorizado(chamadoId, usuario);
        return mensagemRepository.findByChamadoIdOrderByCriadoEmAsc(chamado.getId()).stream()
                .map(MensagemSuporteResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public MensagemSuporteResponseDTO adicionarMensagem(
            Long chamadoId,
            String textoMensagem,
            MultipartFile anexoPdf,
            String emailUsuario
    ) {
        if (textoMensagem == null || textoMensagem.isBlank()) {
            throw new RegraNegocioException("A mensagem não pode estar vazia.");
        }
        Usuario usuario = buscarUsuario(emailUsuario);
        ChamadoSuporte chamado = buscarChamadoAutorizado(chamadoId, usuario);

        String caminhoAnexo = null;
        if (anexoPdf != null && !anexoPdf.isEmpty()) {
            caminhoAnexo = armazenamentoService.salvarPdfPrivado("suporte", anexoPdf);
        }

        if (usuario.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR) {
            Profissional prof = profissionalRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Perfil profissional não localizado."));
            if (chamado.getProfissionalDesignado() == null) {
                chamado.setProfissionalDesignado(prof);
            }
            if (chamado.getStatus() == 1) {
                chamado.setStatus((short) 2);
            }
            chamadoRepository.save(chamado);
        }

        MensagemSuporte salva = mensagemRepository.save(new MensagemSuporte(
                chamado,
                usuario,
                textoMensagem.trim(),
                caminhoAnexo
        ));

        auditoriaService.registrar(
                "MENSAGEM_SUPORTE",
                salva.getId(),
                "CREATE",
                "Mensagem registrada no chamado ID " + chamado.getId() + ".",
                usuario.getId()
        );
        return MensagemSuporteResponseDTO.fromEntity(salva);
    }

    @Transactional
    public ChamadoResponseDTO atualizarStatus(Long chamadoId, Short novoStatus, String emailUsuario) {
        if (novoStatus == null || novoStatus < 1 || novoStatus > 3) {
            throw new RegraNegocioException("Status de chamado inválido. Use 1 (Aberto), 2 (Em Atendimento) ou 3 (Concluído).");
        }
        Usuario usuario = buscarUsuario(emailUsuario);
        if (usuario.getPerfil() != PerfilUsuario.EQUIPE_MULTIDISCIPLINAR && usuario.getPerfil() != PerfilUsuario.ADMIN) {
            throw new AcessoNegadoPerfilException("Apenas a equipe multidisciplinar pode alterar o status do atendimento.");
        }
        ChamadoSuporte chamado = buscarChamadoAutorizado(chamadoId, usuario);
        if (usuario.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR && chamado.getProfissionalDesignado() == null) {
            profissionalRepository.findByUsuarioId(usuario.getId()).ifPresent(chamado::setProfissionalDesignado);
        }
        chamado.setStatus(novoStatus);
        ChamadoSuporte salvo = chamadoRepository.save(chamado);

        auditoriaService.registrar(
                "CHAMADO_SUPORTE",
                salvo.getId(),
                "STATUS_CHANGE",
                "Status do chamado atualizado para " + novoStatus + ".",
                usuario.getId()
        );
        return ChamadoResponseDTO.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public InputStreamResource obterAnexoMensagem(Long mensagemId, String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);
        MensagemSuporte mensagem = mensagemRepository.findById(mensagemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Mensagem não encontrada."));
        buscarChamadoAutorizado(mensagem.getChamado().getId(), usuario);
        return armazenamentoService.abrirRecursoPrivado(mensagem.getFicheiroAnexoPath());
    }

    private ChamadoSuporte buscarChamadoAutorizado(Long chamadoId, Usuario usuario) {
        ChamadoSuporte chamado = chamadoRepository.findById(chamadoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado de suporte não encontrado."));

        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            return chamado;
        }
        if (usuario.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR) {
            Profissional prof = profissionalRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AcessoNegadoPerfilException("Perfil profissional não localizado."));
            if (!pertenceAoProfissional(chamado, prof)) {
                throw new AcessoNegadoPerfilException("Acesso restrito ao profissional designado (RS003).");
            }
            return chamado;
        }
        if (chamado.getRemetenteUsuario().getId().equals(usuario.getId())) {
            return chamado;
        }
        if (usuario.getPerfil() == PerfilUsuario.PAIS) {
            boolean ehResponsavelDoAluno = buscarAlunosDoResponsavel(usuario.getId()).stream()
                    .anyMatch(a -> a.getId().equals(chamado.getAluno().getId()));
            if (ehResponsavelDoAluno) {
                return chamado;
            }
        }
        throw new AcessoNegadoPerfilException("Você não tem permissão para acessar este atendimento (RS003).");
    }

    private boolean pertenceAoProfissional(ChamadoSuporte chamado, Profissional prof) {
        if (chamado.getProfissionalDesignado() != null) {
            return chamado.getProfissionalDesignado().getId().equals(prof.getId());
        }
        return chamado.getEspecialidadeAlvo().equals(prof.getEspecialidade());
    }

    private Aluno resolverAlunoParaChamado(Usuario usuario, Long alunoIdInformado) {
        if (usuario.getPerfil() == PerfilUsuario.CRIANCA) {
            return alunoRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Cadastro do aluno não encontrado."));
        }
        if (usuario.getPerfil() == PerfilUsuario.PAIS) {
            List<Aluno> alunos = buscarAlunosDoResponsavel(usuario.getId());
            if (alunos.isEmpty()) {
                throw new RegraNegocioException("Nenhum aluno vinculado ao responsável para abrir atendimento.");
            }
            if (alunoIdInformado == null) {
                return alunos.get(0);
            }
            return alunos.stream()
                    .filter(a -> a.getId().equals(alunoIdInformado))
                    .findFirst()
                    .orElseThrow(() -> new AcessoNegadoPerfilException("Aluno informado não pertence ao responsável autenticado."));
        }
        if (alunoIdInformado == null) {
            throw new RegraNegocioException("Informe o aluno para abrir um chamado.");
        }
        return alunoRepository.findById(alunoIdInformado)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
    }

    private List<Aluno> buscarAlunosDoResponsavel(Long usuarioId) {
        return responsavelRepository.findByUsuarioId(usuarioId)
                .map(Responsavel::getId)
                .map(alunoRepository::findByResponsavelId)
                .orElse(List.of());
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));
    }
}
