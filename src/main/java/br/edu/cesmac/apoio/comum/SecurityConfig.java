package br.edu.cesmac.apoio.comum;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName(null);

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(requestHandler)
                // Permite login e pré-cadastros públicos sem exigir token prévio em primeira visita
                .ignoringRequestMatchers("/api/auth/login", "/api/cadastro/**")
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/*.html",
                    "/css/**",
                    "/js/**",
                    "/assets/**"
                ).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/cadastro/**").permitAll()
                .requestMatchers("/api/equipe/**").hasAnyRole("EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/api/guias/**").hasAnyRole("PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/api/materiais/**").hasAnyRole("CRIANCA", "PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/api/assistiva/**").hasAnyRole("CRIANCA", "PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/api/suporte/**").hasAnyRole("CRIANCA", "PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/api/agendamentos/**").hasAnyRole("CRIANCA", "PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/api/notificacoes/**").hasAnyRole("CRIANCA", "PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/arquivos/suporte/**").hasAnyRole("CRIANCA", "PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .requestMatchers("/arquivos/**").hasAnyRole("PAIS", "EQUIPE_MULTIDISCIPLINAR", "ADMIN")
                .anyRequest().authenticated()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) -> {
                    String accept = request.getHeader("Accept");
                    if (accept != null && accept.contains("application/json")) {
                        response.setStatus(HttpServletResponse.SC_OK);
                        return;
                    }
                    response.sendRedirect("/index.html");
                })
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"message\":\"Autenticação obrigatória para acessar este recurso.\"}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"message\":\"Acesso negado para o perfil autenticado.\"}");
                })
            );

        return http.build();
    }
}
