package br.senai.dsw.agenciaviagem.config;

import br.senai.dsw.agenciaviagem.security.CustomAccessDeniedHandler;
import br.senai.dsw.agenciaviagem.security.JwtAuthenticationEntryPoint;
import br.senai.dsw.agenciaviagem.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuracao central do Spring Security.
 *
 * - Autenticacao stateless via JWT (sem sessao / sem formulario de login).
 * - Matriz de autorizacao por perfil (ROLE_ADMIN, ROLE_USER).
 * - Respostas JSON para 401 (nao autenticado) e 403 (sem permissao).
 *
 * Matriz de permissoes da API:
 *   /api/auth/**                          -> publico (login e registro)
 *   Swagger (swagger-ui, v3/api-docs)     -> publico (documentacao)
 *   POST   /api/destinos                  -> ADMIN
 *   PUT    /api/destinos/{id}             -> ADMIN
 *   DELETE /api/destinos/{id}             -> ADMIN
 *   GET    /api/destinos/**               -> ADMIN e USER
 *   PATCH  /api/destinos/{id}/avaliacao   -> ADMIN e USER
 *   POST   /api/destinos/{id}/reservas    -> ADMIN e USER
 *   qualquer outra rota                   -> autenticado
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint authenticationEntryPoint,
                          CustomAccessDeniedHandler accessDeniedHandler) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Rotas publicas
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml").permitAll()

                        // Acoes disponiveis para ADMIN e USER (regras especificas primeiro)
                        .requestMatchers(HttpMethod.PATCH, "/api/destinos/*/avaliacao")
                                .hasAnyRole("ADMIN", "USER")
                        .requestMatchers(HttpMethod.POST, "/api/destinos/*/reservas")
                                .hasAnyRole("ADMIN", "USER")
                        .requestMatchers(HttpMethod.GET, "/api/destinos/**")
                                .hasAnyRole("ADMIN", "USER")

                        // Mutacoes de destino: apenas ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/destinos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/destinos/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/destinos/*").hasRole("ADMIN")

                        // Demais rotas exigem autenticacao
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
