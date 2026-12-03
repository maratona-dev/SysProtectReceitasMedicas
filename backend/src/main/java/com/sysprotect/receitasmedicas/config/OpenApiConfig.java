package com.sysprotect.receitasmedicas.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sysprotectOpenApiConfig() {

        String jwtSchemeName = "bearerAuth";

        SecurityScheme securityScheme = new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .name("Authorization")
            .in(SecurityScheme.In.HEADER)
            .description("Insira o JWT no formato: Bearer <access_token>");

        return new OpenAPI()
            .info(new Info()
                .title("SysProtect API - API Corporativa")
                .version("1.0.0")
                .description("API para detecção de fraudes em receitas médicas."))
            .servers(List.of(
                new Server().url("http://localhost:8080").description("Desenvolvimento"),
                new Server().url("https://api.sysprotect.local").description("Produção")
            ))
            .addSecurityItem(new SecurityRequirement().addList(jwtSchemeName))
            .components(new Components().addSecuritySchemes(jwtSchemeName, securityScheme));
    }
}
