package br.fatec.ecommerce.config;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Pré-condição do CDU01: usuário autenticado, com perfil e permissões FORNECEDOR_*.
 * Login por formulário e sessão; usuários em memória (demonstração).
 * O CSRF está desligado para simplificar o front-end em JS puro; em produção, habilite-o.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    public static final String CONSULTAR = "FORNECEDOR_CONSULTAR";
    public static final String INCLUIR = "FORNECEDOR_INCLUIR";
    public static final String ALTERAR = "FORNECEDOR_ALTERAR";
    public static final String INATIVAR = "FORNECEDOR_INATIVAR";
    public static final String ATIVAR = "FORNECEDOR_ATIVAR";

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        RequestMatcher api = request -> request.getRequestURI().startsWith("/api/");

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login.html", "/css/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/fornecedores").hasAuthority(CONSULTAR)
                .requestMatchers(HttpMethod.GET, "/api/fornecedores/*").hasAnyAuthority(CONSULTAR, ALTERAR)
                .requestMatchers(HttpMethod.POST, "/api/fornecedores").hasAuthority(INCLUIR)
                .requestMatchers(HttpMethod.PUT, "/api/fornecedores/*").hasAuthority(ALTERAR)
                .requestMatchers(HttpMethod.POST, "/api/fornecedores/*/inativar").hasAuthority(INATIVAR)
                .requestMatchers(HttpMethod.POST, "/api/fornecedores/*/ativar").hasAuthority(ATIVAR)
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login.html?erro")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html")
                .permitAll())
            .exceptionHandling(erros -> erros
                .defaultAuthenticationEntryPointFor(
                    (req, res, ex) -> json(res, HttpStatus.UNAUTHORIZED, "Sessão expirada. Faça login novamente."), api)
                .accessDeniedHandler(
                    (req, res, ex) -> json(res, HttpStatus.FORBIDDEN, "Você não tem permissão para esta operação.")));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuarios(PasswordEncoder encoder,
                                       @Value("${app.admin.senha:admin123}") String senhaAdmin,
                                       @Value("${app.consulta.senha:consulta123}") String senhaConsulta) {
        UserDetails admin = User.withUsername("administrador")
                .password(encoder.encode(senhaAdmin))
                .authorities("ROLE_ADMINISTRADOR", CONSULTAR, INCLUIR, ALTERAR, INATIVAR, ATIVAR)
                .build();
        // Perfil restrito, só para demonstrar o controle de permissões
        UserDetails consulta = User.withUsername("consulta")
                .password(encoder.encode(senhaConsulta))
                .authorities("ROLE_CONSULTA", CONSULTAR)
                .build();
        return new InMemoryUserDetailsManager(admin, consulta);
    }

    private static void json(HttpServletResponse res, HttpStatus status, String mensagem) throws IOException {
        res.setStatus(status.value());
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"erros\":[\"" + mensagem + "\"]}");
    }
}
