package br.edu.cesmac.apoio.validacao;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.cadastro.Aluno;
import br.edu.cesmac.apoio.cadastro.Profissional;
import br.edu.cesmac.apoio.cadastro.ProfissionalRepository;
import br.edu.cesmac.apoio.cadastro.Responsavel;
import br.edu.cesmac.apoio.comum.AcessoNegadoPerfilException;
import br.edu.cesmac.apoio.comum.ArmazenamentoPrivadoService;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import br.edu.cesmac.apoio.comum.RegraNegocioException;
import br.edu.cesmac.apoio.comum.StatusCadastro;
import java.util.List;
import java.util.Locale;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValidacaoService {

    private final ValidacaoDocumentalRepository validacaoRepository;
    private final ParecerValidacaoHistoricoRepository parecerRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ArmazenamentoPrivadoService armazenamentoService;
    private final AuditoriaService auditoriaService;

    public ValidacaoService(
            ValidacaoDocumentalRepository validacaoRepository,
            ParecerValidacaoHistoricoRepository parecerRepository,
            UsuarioRepository usuarioRepository,
            ProfissionalRepository profissionalRepository,
            ArmazenamentoPrivadoService armazenamentoService,
            AuditoriaService auditoriaService
    ) {
        this.validacaoRepository = validacaoRepository;
        this.parecerRepository = parecerRepository;
        this.usuarioRepository = usuarioRepository;
        this.profissionalRepository = profissionalRepository;
        this.armazenamentoService = armazenamentoService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<FilaValidacaoItemDTO> listarFila(String busca, Short statusConta, String etapaDocumental) {
        String termo = busca == null ? "" : busca.trim().toLowerCase(Locale.ROOT);
        return validacaoRepository.findAllByOrderByDataSubmissaoAsc().stream()
                .filter(v -> {
                    Aluno aluno = v.getAluno();
                    Responsavel resp = aluno.getResponsavel();
                    boolean matchBusca = termo.isBlank()
                            || aluno.getNome().toLowerCase(Locale.ROOT).contains(termo)
                            || resp.getNomeCompleto().toLowerCase(Locale.ROOT).contains(termo)
                            || aluno.getEmailResponsavel().toLowerCase(Locale.ROOT).contains(termo);
                    boolean matchStatus = statusConta == null || aluno.getStatus().equals(statusConta);
                    boolean matchEtapa = etapaDocumental == null || etapaDocumental.isBlank()
                            || etapaDocumental.equalsIgnoreCase("ALL")
                            || v.getEtapaDocumental().equalsIgnoreCase(etapaDocumental);
                    return matchBusca && matchStatus && matchEtapa;
                })
                .map(v -> new FilaValidacaoItemDTO(
                        v.getAluno().getId(),
                        v.getAluno().getNome(),
                        v.getAluno().getResponsavel().getNomeCompleto(),
                        v.getAluno().getAnoEscolar(),
                        v.getDataSubmissao(),
                        v.getAluno().getStatus(),
                        v.getEtapaDocumental(),
                        v.getDocumentosEnviados()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FilaProfissionalItemDTO> listarFilaProfissionais(String busca, Short statusConta) {
        String termo = busca == null ? "" : busca.trim().toLowerCase(Locale.ROOT);
        return profissionalRepository.findAll().stream()
                .filter(p -> {
                    boolean matchBusca = termo.isBlank()
                            || p.getNomeCompleto().toLowerCase(Locale.ROOT).contains(termo)
                            || p.getEmailProfissional().toLowerCase(Locale.ROOT).contains(termo)
                            || p.getRegistroProfissional().toLowerCase(Locale.ROOT).contains(termo);
                    boolean matchStatus = statusConta == null || p.getStatus().equals(statusConta);
                    return matchBusca && matchStatus;
                })
                .map(p -> new FilaProfissionalItemDTO(
                        p.getId(),
                        p.getUsuario().getId(),
                        p.getNomeCompleto(),
                        p.getRegistroProfissional(),
                        p.getEspecialidade(),
                        p.getStatus(),
                        p.getUsuario().getCriadoEm()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public AnaliseCadastroDTO buscarDetalheAnalise(Long alunoId) {
        ValidacaoDocumental validacao = validacaoRepository.findByAlunoId(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Validação documental não encontrada."));
        Aluno aluno = validacao.getAluno();
        Responsavel resp = aluno.getResponsavel();

        List<AnaliseCadastroDTO.HistoricoItemDTO> historico = auditoriaService
                .listarPorEntidadeERegistro("VALIDACAO_DOCUMENTAL", validacao.getId())
                .stream()
                .map(h -> new AnaliseCadastroDTO.HistoricoItemDTO(
                        h.getOperacao(),
                        h.getDescricao(),
                        h.getOcorridoEm()
                ))
                .toList();

        return new AnaliseCadastroDTO(
                aluno.getId(),
                aluno.getNome(),
                aluno.getDataNascimento(),
                aluno.getAnoEscolar(),
                aluno.getStatus(),
                resp.getNomeCompleto(),
                resp.getUsuario().getEmail(),
                resp.getContato(),
                validacao.getEtapaDocumental(),
                validacao.getDocumentosEnviados(),
                validacao.getDataSubmissao(),
                validacao.getAprovado(),
                validacao.getBloqueadoEdicao(),
                validacao.getParecerValidacao(),
                historico
        );
    }

    @Transactional
    public String registrarDecisao(Long alunoId, DecisaoValidacaoRequestDTO request, String emailAutor) {
        ValidacaoDocumental validacao = validacaoRepository.findByAlunoId(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Validação documental não encontrada."));

        Usuario autor = usuarioRepository.findByEmailIgnoreCase(emailAutor)
                .orElseThrow(() -> new AcessoNegadoPerfilException("Usuário autenticado não localizado."));
        Profissional profissional = profissionalRepository.findByUsuarioId(autor.getId())
                .orElseThrow(() -> new AcessoNegadoPerfilException("Apenas profissionais autorizados podem emitir parecer."));

        String decisaoNormalizada = request.decisao().trim().toUpperCase(Locale.ROOT);
        String parecer = request.parecerValidacao().trim();

        Aluno aluno = validacao.getAluno();
        Responsavel responsavel = aluno.getResponsavel();

        switch (decisaoNormalizada) {
            case "APROVAR", "APROVADO" -> {
                validacao.setEtapaDocumental("APROVADO");
                validacao.setAprovado(true);
                validacao.setBloqueadoEdicao(true);
                validacao.setParecerValidacao(parecer);
                validacao.setProfissionalValidador(profissional);

                aluno.setStatus(StatusCadastro.ATIVO.getCodigo());
                aluno.getUsuario().setStatus(StatusCadastro.ATIVO.getCodigo());
                responsavel.setStatus(StatusCadastro.ATIVO.getCodigo());
                responsavel.getUsuario().setStatus(StatusCadastro.ATIVO.getCodigo());

                parecerRepository.save(new ParecerValidacaoHistorico(validacao, profissional, "APROVADO", parecer));
                auditoriaService.registrar(
                        "VALIDACAO_DOCUMENTAL",
                        validacao.getId(),
                        "APROVACAO",
                        "Cadastro aprovado pela equipe multidisciplinar e acesso liberado.",
                        autor.getId()
                );
                return "Cadastro aprovado com sucesso. Conta alterada para Ativo e registrada na auditoria.";
            }
            case "REJEITAR", "REJEITADO" -> {
                validacao.setEtapaDocumental("REJEITADO");
                validacao.setAprovado(false);
                validacao.setBloqueadoEdicao(false);
                validacao.setParecerValidacao(parecer);
                validacao.setProfissionalValidador(profissional);

                parecerRepository.save(new ParecerValidacaoHistorico(validacao, profissional, "REJEITADO", parecer));
                auditoriaService.registrar(
                        "VALIDACAO_DOCUMENTAL",
                        validacao.getId(),
                        "REJEICAO",
                        "Validação rejeitada com justificativa fundamentada.",
                        autor.getId()
                );
                return "Rejeição fundamentada registrada. O responsável será orientado a corrigir os documentos.";
            }
            case "REAVALIACAO" -> {
                validacao.setEtapaDocumental("REAVALIACAO");
                validacao.setParecerValidacao(parecer);
                validacao.setProfissionalValidador(profissional);

                parecerRepository.save(new ParecerValidacaoHistorico(validacao, profissional, "REAVALIACAO", parecer));
                auditoriaService.registrar(
                        "VALIDACAO_DOCUMENTAL",
                        validacao.getId(),
                        "REAVALIACAO",
                        "Solicitação formal de reavaliação documental registrada.",
                        autor.getId()
                );
                return "Solicitação formal de reavaliação registrada na trilha de auditoria.";
            }
            default -> throw new RegraNegocioException("Decisão inválida. Utilize APROVAR, REJEITAR ou REAVALIACAO.");
        }
    }

    /**
     * Streaming autenticado de documento probatório com validação estrita de perfil/vínculo (RS002 / ADR 0003).
     */
    @Transactional(readOnly = true)
    public InputStreamResource obterDocumentoAutenticado(Long alunoId, String tipo, String emailSolicitante) {
        Usuario solicitante = usuarioRepository.findByEmailIgnoreCase(emailSolicitante)
                .orElseThrow(() -> new AcessoNegadoPerfilException("Sessão inválida."));
        if (solicitante.getStatus() != StatusCadastro.ATIVO.getCodigo()) {
            throw new AcessoNegadoPerfilException("Apenas contas ativas podem visualizar documentos.");
        }

        ValidacaoDocumental validacao = validacaoRepository.findByAlunoId(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Documentos não encontrados para este aluno."));

        boolean autorizadoEquipe = solicitante.getPerfil() == PerfilUsuario.EQUIPE_MULTIDISCIPLINAR
                || solicitante.getPerfil() == PerfilUsuario.ADMIN;
        boolean autorizadoResponsavel = solicitante.getPerfil() == PerfilUsuario.PAIS
                && validacao.getAluno().getResponsavel().getUsuario().getId().equals(solicitante.getId());

        if (!autorizadoEquipe && !autorizadoResponsavel) {
            throw new AcessoNegadoPerfilException("Sem permissão para acessar documentos deste aluno.");
        }

        String caminho = switch (tipo.toLowerCase(Locale.ROOT)) {
            case "historico" -> validacao.getHistoricoEscolarPath();
            case "laudo" -> validacao.getLaudoPsicologicoPath();
            case "relatorio" -> validacao.getRelatorioOrientacaoPath();
            default -> throw new RegraNegocioException("Tipo de documento inválido.");
        };

        return armazenamentoService.abrirRecursoPrivado(caminho);
    }
}
