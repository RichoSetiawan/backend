package com.minicommerce.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Mini Commerce Analytics API",
        version = "1.0",
        description = "REST API for Mini Commerce Analytics System — OLTP + OLAP + AI Insight",
        contact = @Contact(name = "Mini Commerce")
    ),
    servers = @Server(url = "/", description = "Local Dev Server")
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Masukkan JWT token dari endpoint /api/auth/login"
)
public class OpenApiConfig {
    // Config is driven by annotations
}
