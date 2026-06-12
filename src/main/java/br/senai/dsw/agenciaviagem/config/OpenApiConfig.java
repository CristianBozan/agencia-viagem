package br.senai.dsw.agenciaviagem.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracao dos metadados expostos pelo Swagger UI / OpenAPI.
 * Inclui o esquema de seguranca JWT (bearerAuth) para permitir testar
 * endpoints protegidos diretamente pelo botao "Authorize" do Swagger UI.
 *
 * Acessivel em:
 *   - http://localhost:8080/swagger-ui.html
 *   - http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI agenciaViagemOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME, new SecurityScheme()
                                .name(SECURITY_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Cole o token obtido em POST /api/auth/login")))
                .info(new Info()
                        .title("API Agencia de Viagem")
                        .version("2.0.0")
                        .description("""
                                API RESTful para gerenciamento de destinos de viagem, \
                                avaliacoes e reservas de pacotes.

                                Desafio 3 da disciplina Desenvolvimento de Sistemas Web (SENAI SC): \
                                integracao com PostgreSQL via Spring Data JPA e seguranca com \
                                Spring Security + JWT (autenticacao e autorizacao por perfil).

                                Faca login em POST /api/auth/login para obter um token JWT e \
                                clique em "Authorize" para enviar o token nas demais chamadas.""")
                        .contact(new Contact()
                                .name("Grupo 10 - DSW")
                                .email("cristianbozan91@gmail.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
