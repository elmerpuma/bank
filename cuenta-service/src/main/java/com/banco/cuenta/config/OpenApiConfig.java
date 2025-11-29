package com.banco.cuenta.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI (Swagger) para documentación de la API
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cuenta Service API")
                        .version("1.0.0")
                        .description("API REST reactiva para gestión de cuentas bancarias. " +
                                "Utiliza Spring WebFlux para programación reactiva y no bloqueante. " +
                                "Se comunica con el servicio de clientes para validar la existencia de clientes.")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("dev@banco.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8082")
                                .description("Servidor de desarrollo"),
                        new Server()
                                .url("https://api.banco.com")
                                .description("Servidor de producción")
                ));
    }
}


