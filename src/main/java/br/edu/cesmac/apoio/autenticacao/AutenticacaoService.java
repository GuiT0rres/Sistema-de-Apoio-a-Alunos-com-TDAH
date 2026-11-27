package br.edu.cesmac.apoio.autenticacao;

import br.edu.cesmac.apoio.comum.AcessoNegadoPerfilException;
import br.edu.cesmac.apoio.comum.AuditoriaService;
import br.edu.cesmac.apoio.comum.PerfilUsuario;
import br.edu.cesmac.apoio.comum.StatusCadastro;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacaoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AutenticacaoService.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public AutenticacaoService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuditoriaService auditoriaService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public LoginResponseDTO autenticar(LoginRequestDTO request, HttpServletRequest httpRequest) {
        String emailNormalizado = request.email().trim().toLowerCase();
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmailIgnoreCase(emailNormalizado);

        if (usuarioOpt.isEmpty() || !passwordEncoder.matches(request.senha(), usuarioOpt.get().getSenhaHash())) {
            LOGGER.info("Tentativa de autenticação rejeitada por credenciais inválidas.");
            throw new BadCredentialsException("E-mail ou senha inválidos.");
        }

        Usuario usuario = usuarioOpt.get();
        if (usuario.getStatus() == StatusCadastro.PENDENTE_APROVACAO.getCodigo()) {
            throw new AcessoNegadoPerfilException(
                    "Seu cadastro ainda está pendente de validação pela equipe do Cesmac."
            );
        }
        if (usuario.getStatus() != StatusCadastro.ATIVO.getCodigo()) {
            throw new AcessoNegadoPerfilException(
                    "Sua conta não está ativa no momento. Entre em contato com a equipe do Cesmac."
            );
        }

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                usuario.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name()))
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        auditoriaService.registrar("USUARIO", usuario.getId(), "LOGIN", "Autenticação realizada com sucesso.", usuario.getId());

        return new LoginResponseDTO(
                "Acesso liberado! Redirecionando...",
                usuario.getPerfil().name(),
                definirDestino(usuario.getPerfil())
        );
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioSessaoDTO> obterSessaoAtual(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        return usuarioRepository.findByEmailIgnoreCase(authentication.getName())
                .map(u -> new UsuarioSessaoDTO(u.getId(), u.getEmail(), u.getPerfil().name(), u.getStatus()));
    }

    private String definirDestino(PerfilUsuario perfil) {
        return switch (perfil) {
            case EQUIPE_MULTIDISCIPLINAR, ADMIN -> "/equipe-fila-validacao.html";
            case PAIS -> "/cadastro-aluno.html";
            case CRIANCA -> "/index.html";
        };
    }
}
