package br.edu.cesmac.apoio.agendamento;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.cadastro.Aluno;
import br.edu.cesmac.apoio.cadastro.AlunoRepository;
import br.edu.cesmac.apoio.cadastro.Profissional;
import br.edu.cesmac.apoio.cadastro.ProfissionalRepository;
import br.edu.cesmac.apoio.cadastro.Responsavel;
import br.edu.cesmac.apoio.cadastro.ResponsavelRepository;
import br.edu.cesmac.apoio.comum.AcessoNegadoPerfilException;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import br.edu.cesmac.apoio.comum.RegraNegocioException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgendamentoService {

    private final AgendamentoSessaoRepository agendamentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final ResponsavelRepository responsavelRepository;
    private final ProfissionalRepository profissionalRepository;
    private final AuditoriaService auditoriaService;
    private final Clock clock;

    @Autowired
    public AgendamentoService(
            AgendamentoSessaoRepository agendamentoRepository,
            UsuarioRepository usuarioRepository,
            AlunoRepository alunoRepository,
            ResponsavelRepository responsavelRepository,
            ProfissionalRepository profissionalRepository,
            AuditoriaService auditoriaService
    ) {
        this(
                agendamentoRepository,
                usuarioRepository,
                alunoRepository,
                responsavelRepository,
                profissionalRepository,
                auditoriaService,
                Clock.systemDefaultZone()
        );
    }

    AgendamentoService(
            AgendamentoSessaoRepository agendamentoRepository,
            UsuarioRepository usuarioRepository,
            AlunoRepository alunoRepository,
            ResponsavelRepository responsavelRepository,
            ProfissionalRepository profissionalRepository,
            AuditoriaService auditoriaService,
            Clock clock
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.responsavelRepository = responsavelRepository;
        this.profissionalRepository = profissionalRepository;
        this.auditoriaService = auditoriaService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ProfissionalDisponivelDTO> listarProfissionaisAtivos() {
        return profissionalRepository.findByStatusOrderByNomeCompletoAsc((short) 2).stream()
                .map(ProfissionalDisponivelDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponseDTO> listarAgendamentos(String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);
        LocalDateTime agora = LocalDateTime.now(clock);

        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            return agendamentoRepository.findAllByOrderByDataHoraSessaoAsc().stream()
                    .map(a -> AgendamentoResponseDTO.fromEntity(a, agora))
                    .toList();
        }
        if (usuario.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR) {
            Profissional prof = profissionalRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Perfil profissional não localizado."));
            return agendamentoRepository.findByProfissionalIdOrderByDataHoraSessaoAsc(prof.getId()).stream()
                    .map(a -> AgendamentoResponseDTO.fromEntity(a, agora))
                    .toList();
        }
        if (usuario.getPerfil() == PerfilUsuario.PAIS) {
            List<Long> alunosIds = buscarAlunosDoResponsavel(usuario.getId()).stream()
                    .map(Aluno::getId)
                    .toList();
            if (!alunosIds.isEmpty()) {
                return agendamentoRepository.findByAlunoIdInOrderByDataHoraSessaoAsc(alunosIds).stream()
                        .map(a -> AgendamentoResponseDTO.fromEntity(a, agora))
                        .toList();
            }
        }
        return agendamentoRepository.findBySolicitanteUsuarioIdOrderByDataHoraSessaoAsc(usuario.getId()).stream()
                .map(a -> AgendamentoResponseDTO.fromEntity(a, agora))
                .toList();
    }

    @Transactional
    public AgendamentoResponseDTO solicitarAgendamento(String emailUsuario, NovoAgendamentoRequestDTO dto) {
        Usuario usuario = buscarUsuario(emailUsuario);
        LocalDateTime agora = LocalDateTime.now(clock);

        if (!dto.dataHoraSessao().isAfter(agora.plusHours(1))) {
            throw new RegraNegocioException("Escolha uma data e horário futuros para a sessão virtual.");
        }

        Profissional profissional = profissionalRepository.findById(dto.profissionalId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado."));
        if (profissional.getStatus() != 2) {
            throw new RegraNegocioException("Apenas profissionais ativos podem receber novos agendamentos.");
        }

        Aluno aluno = resolverAluno(usuario, dto.alunoId());
        String salaVirtual = "https://meet.cesmac.edu.br/apoio-" + UUID.randomUUID().toString().substring(0, 8);

        AgendamentoSessao salvo = agendamentoRepository.save(new AgendamentoSessao(
                usuario,
                aluno,
                profissional,
                dto.dataHoraSessao(),
                salaVirtual
        ));

        auditoriaService.registrar(
                "AGENDAMENTO_SESSAO",
                salvo.getId(),
                "CREATE",
                "Sessão virtual solicitada com profissional ID " + profissional.getId() + ".",
                usuario.getId()
        );
        return AgendamentoResponseDTO.fromEntity(salvo, agora);
    }

    @Transactional
    public AgendamentoResponseDTO atualizarStatusOuReagendar(
            Long agendamentoId,
            AtualizarAgendamentoRequestDTO dto,
            String emailUsuario
    ) {
        Usuario usuario = buscarUsuario(emailUsuario);
        LocalDateTime agora = LocalDateTime.now(clock);
        AgendamentoSessao agendamento = buscarAgendamentoAutorizado(agendamentoId, usuario);

        boolean querCancelar = dto.status() != null && dto.status() == 4;
        boolean querReagendar = dto.novaDataHoraSessao() != null;

        if (querCancelar || querReagendar) {
            // Regra RF008 / Spec 0004: cancelamento ou reagendamento exige >= 24h de antecedência
            if (agendamento.getDataHoraSessao().isBefore(agora.plusHours(24))) {
                throw new RegraNegocioException(
                        "Cancelamento ou reagendamento só é permitido com antecedência mínima de 24 horas (RF008)."
                );
            }
        }

        if (querReagendar) {
            if (!dto.novaDataHoraSessao().isAfter(agora.plusHours(24))) {
                throw new RegraNegocioException("A nova data da sessão deve ter pelo menos 24 horas de antecedência.");
            }
            agendamento.setDataHoraSessao(dto.novaDataHoraSessao());
        }

        if (dto.status() != null) {
            boolean ehEquipeOuAdmin = usuario.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR
                    || usuario.getPerfil() == PerfilUsuario.ADMIN;
            if ((dto.status() == 2 || dto.status() == 3) && !ehEquipeOuAdmin) {
                throw new AcessoNegadoPerfilException("Apenas a equipe multidisciplinar pode confirmar ou concluir sessões.");
            }
            agendamento.setStatus(dto.status());
        }

        if (dto.linkSalaVirtual() != null && !dto.linkSalaVirtual().isBlank()) {
            if (usuario.getPerfil() != PerfilUsuario.EQUIPE_MULTIDISCIPLINAR
                    && usuario.getPerfil() != PerfilUsuario.ADMIN) {
                throw new AcessoNegadoPerfilException("Apenas a equipe pode atualizar o link da sala virtual.");
            }
            agendamento.setLinkSalaVirtual(dto.linkSalaVirtual().trim());
        }

        AgendamentoSessao salvo = agendamentoRepository.save(agendamento);
        auditoriaService.registrar(
                "AGENDAMENTO_SESSAO",
                salvo.getId(),
                querCancelar ? "CANCEL" : (querReagendar ? "RESCHEDULE" : "STATUS_CHANGE"),
                "Agendamento atualizado (status=" + salvo.getStatus() + ").",
                usuario.getId()
        );
        return AgendamentoResponseDTO.fromEntity(salvo, agora);
    }

    private AgendamentoSessao buscarAgendamentoAutorizado(Long id, Usuario usuario) {
        AgendamentoSessao agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado."));

        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            return agendamento;
        }
        if (usuario.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR) {
            Profissional prof = profissionalRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AcessoNegadoPerfilException("Perfil profissional não localizado."));
            if (!agendamento.getProfissional().getId().equals(prof.getId())) {
                throw new AcessoNegadoPerfilException("Acesso restrito ao profissional da sessão (RS003).");
            }
            return agendamento;
        }
        if (agendamento.getSolicitanteUsuario().getId().equals(usuario.getId())) {
            return agendamento;
        }
        if (usuario.getPerfil() == PerfilUsuario.PAIS) {
            boolean ehResponsavel = buscarAlunosDoResponsavel(usuario.getId()).stream()
                    .anyMatch(a -> a.getId().equals(agendamento.getAluno().getId()));
            if (ehResponsavel) {
                return agendamento;
            }
        }
        throw new AcessoNegadoPerfilException("Você não tem permissão para alterar este agendamento (RS003).");
    }

    private Aluno resolverAluno(Usuario usuario, Long alunoIdInformado) {
        if (usuario.getPerfil() == PerfilUsuario.CRIANCA) {
            return alunoRepository.findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Cadastro do aluno não encontrado."));
        }
        if (usuario.getPerfil() == PerfilUsuario.PAIS) {
            List<Aluno> alunos = buscarAlunosDoResponsavel(usuario.getId());
            if (alunos.isEmpty()) {
                throw new RegraNegocioException("Nenhum aluno vinculado encontrado para agendamento.");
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
            throw new RegraNegocioException("Informe o aluno para criar o agendamento.");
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
