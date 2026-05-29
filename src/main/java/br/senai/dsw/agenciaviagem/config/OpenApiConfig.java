package br.senai.dsw.agenciaviagem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracao dos metadados expostos pelo Swagger UI / OpenAPI.
 * Acessivel em:
 *   - http://localhost:8080/swagger-ui.html
 *   - http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI agenciaViagemOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Agencia de Viagem")
                        .version("1.0.0")
                        .description("""
                                API RESTful para gerenciamento de destinos de viagem, \
                                avaliacoes e reservas de pacotes.

                                Desenvolvido como Desafio 2 da disciplina \
                                Desenvolvimento de Sistemas Web (SENAI SC).

                                **Grupo 10:** Camila Sixel Cordeiro, Carlos Guilherme da Silva Buske, \
                                Cristian Diego Bozan, Michel Angelo da Silva Tuma.""")
                        .contact(new Contact()
                                .name("Grupo 10 - DSW")
                                .email("cristianbozan91@gmail.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
