package com.laitusneo.eschool.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;

import java.util.List;

@Configuration
@OpenAPIDefinition(
    info = @Info(title = "E-School Management System API", version = "1.0", description = "Secure API Documentation for E-School Management System"),
    security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)


public class SwaggerConfig {

    @Bean
    public OpenApiCustomizer tagRenamerCustomizer() {
        return openApi -> {
            // Rename tags in the top-level tag list
            if (openApi.getTags() != null) {
                openApi.getTags().forEach(tag -> {
                    if ("auth-controller".equals(tag.getName())) {
                        tag.setName("Auth Controller");
                    } else if ("school-controller".equals(tag.getName())) {
                        tag.setName("School Controller");
                    }
                });
            }
            // Ensure operations reference the renamed tags as well
            if (openApi.getPaths() != null) {
                openApi.getPaths().forEach((path, pathItem) ->
                    pathItem.readOperations().forEach(operation -> {
                        List<String> tags = operation.getTags();
                        if (tags != null) {
                            for (int i = 0; i < tags.size(); i++) {
                                String name = tags.get(i);
                                if ("auth-controller".equals(name)) {
                                    tags.set(i, "Auth Controller");
                                } else if ("school-controller".equals(name)) {
                                    tags.set(i, "School Controller");
                                }
                            }
                        }
                    })
                );
            }
        };
    }
}
