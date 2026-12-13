package com.skg.eventorganisers.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI metadata and bearer auth scheme.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI skgEventOrganisersOpenAPI() {
        final String schemeName = "Bearer Authentication";
        return new OpenAPI()
                .info(new Info()
                        .title("SKG Event Organisers API")
                        .description("REST API for the SKG Event Organisers event ticket booking and management system.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Shrikanth S Sanagoudar")
                                .email("shrikanth.sanagoudar@users.noreply.github.com")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components().addSecuritySchemes(schemeName,
                        new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
