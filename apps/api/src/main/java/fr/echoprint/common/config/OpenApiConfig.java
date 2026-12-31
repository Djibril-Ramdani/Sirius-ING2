package fr.echoprint.common.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;

/** Informations générales du contrat OpenAPI, affichées en haut de Swagger UI. */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "EchoPrint API",
                version = "v1",
                description = "Mesurer, surveiller et réduire l'empreinte énergétique d'un parc informatique."),
        servers = @Server(url = "/", description = "Serveur courant"))
public class OpenApiConfig {
}