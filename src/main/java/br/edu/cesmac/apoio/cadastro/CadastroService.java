package br.edu.cesmac.apoio.cadastro;

import br.edu.cesmac.apoio.autenticacao.Usuario;
import br.edu.cesmac.apoio.autenticacao.UsuarioRepository;
import br.edu.cesmac.apoio.comum.ArmazenamentoPrivadoService;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.CpfValidator;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.RecursoNaoEncontradoException;
import br.edu.cesmac.apoio.comum.RegraNegocioException;
import br.edu.cesmac.apoio.comum.StatusCadastro;
import br.edu.cesmac.apoio.validacao.ValidacaoDocumental;
import br.edu.cesmac.apoio.validacao.ValidacaoDocumentalRepository;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CadastroService {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final ResponsavelRepository responsavelRepository;
    private final AlunoRepository alunoRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ValidacaoDocumentalRepository validacaoRepository;
    private final ArmazenamentoPrivadoService armazenamentoService;
    private final AuditoriaService auditoriaService;
    private final PasswordEncoder passwordEncoder;

    public CadastroService(
            UsuarioRepository usuarioRepository,
            ResponsavelRepository responsavelRepository,
            AlunoRepository alunoRepository,
            ProfissionalRepository profissionalRepository,
            ValidacaoDocumentalRepository validacaoRepository,
            ArmazenamentoPrivadoService armazenamentoService,
            AuditoriaService auditoriaService,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.responsavelRepository = responsavelRepository;
        this.alunoRepository = alunoRepository;
        this.profissionalRepository = profissionalRepository;
        this.validacaoRepository = validacaoRepository;
        this.armazenamentoService = armazenamentoService;
        this.auditoriaService = auditoriaService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Long cadastrarResponsavel(ResponsavelCadastroRequestDTO req) {
        String cpfNormalizado = CpfValidator.normalizarEValidar(req.cpf());
        String emailNormalizado = req.email().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new RegraNegocioException("Já existe uma conta cadastrada com este e-mail.");
        }
        if (responsavelRepository.existsByCpf(cpfNormalizado)) {
            throw new RegraNegocioException("Já existe um responsável cadastrado com este CPF.");
        }

        String cepNormalizado = formatarCep(req.cep());
        Usuario usuario = usuarioRepository.save(new Usuario(
                emailNormalizado,
                gerarSenhaTemporariaHash(),
                PerfilUsuario.PAIS,
                StatusCadastro.PENDENTE_APROVACAO
        ));

        Responsavel responsavel = responsavelRepository.save(new Responsavel(
                usuario,
                cpfNormalizado,
                req.nomeCompleto().trim(),
                req.contato().trim(),
                cepNormalizado,
                req.logradouro().trim(),
                req.numero().trim(),
                req.bairro().trim(),
                req.municipio().trim(),
                req.uf().trim().toUpperCase(Locale.ROOT),
                req.consentimentoLgpdEca()
        ));

        auditoriaService.registrar(
                "RESPONSAVEL",
                responsavel.getId(),
                "INSERT",
                "Pré-cadastro de responsável legal registrado com consentimento LGPD/ECA.",
                usuario.getId()
        );
        return responsavel.getId();
    }

    @Transactional
    public Long cadastrarAlunoEDocumentos(
            Long responsavelId,
            String nome,
            String dataNascimentoBr,
            Short anoEscolar,
            MultipartFile historicoEscolar,
            MultipartFile laudoPsicologico,
            MultipartFile relatorioOrientacao
    ) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Informe o nome completo do aluno.");
        }
        if (anoEscolar == null || anoEscolar < 5 || anoEscolar > 9) {
            throw new RegraNegocioException("O ano escolar deve estar estritamente entre o 5º e o 9º ano.");
        }

        LocalDate dataNascimento = parseDataNascimento(dataNascimentoBr);
        Responsavel responsavel = responsavelRepository.findById(responsavelId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Responsável vinculado não encontrado."));

        String emailAlunoTecnico = "aluno." + System.currentTimeMillis() + "@interno.cesmac.local";
        Usuario usuarioAluno = usuarioRepository.save(new Usuario(
                emailAlunoTecnico,
                gerarSenhaTemporariaHash(),
                PerfilUsuario.CRIANCA,
                StatusCadastro.PENDENTE_APROVACAO
        ));

        Aluno aluno = alunoRepository.save(new Aluno(
                usuarioAluno,
                responsavel,
                nome.trim(),
                dataNascimento,
                anoEscolar,
                "NAO_INFORMADO",
                responsavel.getUsuario().getEmail()
        ));

        ValidacaoDocumental validacao = new ValidacaoDocumental(aluno);
        String subpasta = "docs/" + aluno.getId();

        if (historicoEscolar != null && !historicoEscolar.isEmpty()) {
            validacao.setHistoricoEscolarPath(armazenamentoService.salvarPdfPrivado(subpasta, historicoEscolar));
        }
        if (laudoPsicologico != null && !laudoPsicologico.isEmpty()) {
            validacao.setLaudoPsicologicoPath(armazenamentoService.salvarPdfPrivado(subpasta, laudoPsicologico));
        }
        if (relatorioOrientacao != null && !relatorioOrientacao.isEmpty()) {
            validacao.setRelatorioOrientacaoPath(armazenamentoService.salvarPdfPrivado(subpasta, relatorioOrientacao));
        }
        validacao.atualizarContagemDocumentos();
        validacaoRepository.save(validacao);

        auditoriaService.registrar(
                "ALUNO",
                aluno.getId(),
                "INSERT",
                "Cadastro de aluno e submissão documental inicial registrados.",
                responsavel.getUsuario().getId()
        );
        return aluno.getId();
    }

    @Transactional
    public Long cadastrarProfissional(ProfissionalCadastroRequestDTO req) {
        String cpfNormalizado = CpfValidator.normalizarEValidar(req.cpf());
        String emailNormalizado = req.emailProfissional().trim().toLowerCase(Locale.ROOT);
        String registroCompleto = req.conselhoUf().trim() + " " + req.numeroRegistro().trim();

        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new RegraNegocioException("Já existe uma conta cadastrada com este e-mail profissional.");
        }
        if (profissionalRepository.existsByCpf(cpfNormalizado)) {
            throw new RegraNegocioException("Já existe um profissional cadastrado com este CPF.");
        }
        if (profissionalRepository.existsByRegistroProfissionalIgnoreCase(registroCompleto)) {
            throw new RegraNegocioException("Já existe um profissional com este registro de conselho.");
        }

        Usuario usuario = usuarioRepository.save(new Usuario(
                emailNormalizado,
                gerarSenhaTemporariaHash(),
                PerfilUsuario.EQUIPE_MULTIDISCIPLINAR,
                StatusCadastro.PENDENTE_APROVACAO
        ));

        Profissional profissional = profissionalRepository.save(new Profissional(
                usuario,
                req.nomeCompleto().trim(),
                cpfNormalizado,
                emailNormalizado,
                req.conselhoUf().trim(),
                registroCompleto,
                req.especialidade(),
                req.contato().trim(),
                req.declaracaoVeracidade()
        ));

        auditoriaService.registrar(
                "PROFISSIONAL",
                profissional.getId(),
                "INSERT",
                "Pré-cadastro profissional enviado para verificação de registro.",
                usuario.getId()
        );
        return profissional.getId();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResumoDTO> listarUsuarios() {
        List<UsuarioResumoDTO> resultado = new ArrayList<>();

        for (Aluno a : alunoRepository.findAll()) {
            resultado.add(new UsuarioResumoDTO(
                    a.getUsuario().getId(),
                    "A-" + String.format("%03d", a.getId()),
                    a.getNome(),
                    PerfilUsuario.CRIANCA.name(),
                    a.getAnoEscolar(),
                    a.getStatus(),
                    a.getEmailResponsavel(),
                    null,
                    null,
                    false
            ));
        }

        for (Responsavel r : responsavelRepository.findAll()) {
            boolean possuiAtivo = alunoRepository.existsByResponsavelIdAndStatus(
                    r.getId(),
                    StatusCadastro.ATIVO.getCodigo()
            );
            resultado.add(new UsuarioResumoDTO(
                    r.getUsuario().getId(),
                    "R-" + String.format("%03d", r.getId()),
                    r.getNomeCompleto(),
                    PerfilUsuario.PAIS.name(),
                    null,
                    r.getStatus(),
                    r.getUsuario().getEmail(),
                    null,
                    null,
                    possuiAtivo
            ));
        }

        for (Profissional p : profissionalRepository.findAll()) {
            resultado.add(new UsuarioResumoDTO(
                    p.getUsuario().getId(),
                    "P-" + String.format("%03d", p.getId()),
                    p.getNomeCompleto(),
                    PerfilUsuario.EQUIPE_MULTIDISCIPLINAR.name(),
                    null,
                    p.getStatus(),
                    p.getEmailProfissional(),
                    p.getRegistroProfissional(),
                    p.getEspecialidade(),
                    false
            ));
        }

        return resultado;
    }

    @Transactional
    public void atualizarContatoUsuario(Long usuarioId, ContatoAtualizacaoRequestDTO req, String emailAutor) {
        Usuario alvo = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
        Usuario autor = usuarioRepository.findByEmailIgnoreCase(emailAutor)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Autor autenticado não encontrado."));

        String novoEmail = req.email().trim().toLowerCase(Locale.ROOT);
        if (!alvo.getEmail().equalsIgnoreCase(novoEmail) && usuarioRepository.existsByEmailIgnoreCase(novoEmail)) {
            throw new RegraNegocioException("Este e-mail já está em uso por outra conta.");
        }

        alvo.setEmail(novoEmail);
        profissionalRepository.findByUsuarioId(alvo.getId()).ifPresent(p -> p.setEmailProfissional(novoEmail));

        auditoriaService.registrar(
                "USUARIO",
                alvo.getId(),
                "UPDATE_CONTATO",
                "E-mail de contato atualizado por perfil autorizado.",
                autor.getId()
        );
    }

    /**
     * Inativação lógica sem exclusão física (ADR 0004), bloqueando inativação de responsável com aluno ativo (RF002).
     */
    @Transactional
    public void alterarStatusUsuario(Long usuarioId, StatusTransicaoRequestDTO req, String emailAutor) {
        Usuario alvo = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
        Usuario autor = usuarioRepository.findByEmailIgnoreCase(emailAutor)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Autor autenticado não encontrado."));

        StatusCadastro novoStatus = StatusCadastro.porCodigo(req.status());

        responsavelRepository.findByUsuarioId(alvo.getId()).ifPresent(resp -> {
            boolean inativando = novoStatus != StatusCadastro.ATIVO;
            if (inativando && alunoRepository.existsByResponsavelIdAndStatus(resp.getId(), StatusCadastro.ATIVO.getCodigo())) {
                throw new RegraNegocioException(
                        "Inativação bloqueada: não é permitido suspender ou cancelar responsável com aluno ativo vinculado."
                );
            }
            resp.setStatus(novoStatus.getCodigo());
        });

        profissionalRepository.findByUsuarioId(alvo.getId()).ifPresent(p -> p.setStatus(novoStatus.getCodigo()));
        alvo.setStatus(novoStatus.getCodigo());

        auditoriaService.registrar(
                "USUARIO",
                alvo.getId(),
                "UPDATE_STATUS",
                "Status alterado logicamente para " + novoStatus.getDescricao() + ".",
                autor.getId()
        );
    }

    private String gerarSenhaTemporariaHash() {
        byte[] bytes = new byte[24];
        SECURE_RANDOM.nextBytes(bytes);
        return passwordEncoder.encode(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    private String formatarCep(String cep) {
        String digitos = cep.replaceAll("\\D", "");
        if (digitos.length() != 8) {
            throw new RegraNegocioException("CEP inválido. Informe 8 dígitos.");
        }
        return digitos.substring(0, 5) + "-" + digitos.substring(5);
    }

    private LocalDate parseDataNascimento(String dataBr) {
        if (dataBr == null || dataBr.isBlank()) {
            throw new RegraNegocioException("Informe a data de nascimento do aluno.");
        }
        try {
            return LocalDate.parse(dataBr.trim(), DATA_BR);
        } catch (DateTimeParseException ex) {
            throw new RegraNegocioException("Data de nascimento inválida. Utilize o formato dd/mm/aaaa.");
        }
    }
}
