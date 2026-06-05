package com.spring.JavaT.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title       = "Utility Billing System API",
                version     = "1.0",
                description = "WASAC / REG postpaid water and electricity billing.",
                contact = @Contact(
                        name  = "Utility Billing System",
                        email = "admin@utilitybilling.local"
                )
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local development"),
        tags = {
                @Tag(name = "Authentication", description = "Register, login, password reset, email verification"),
                @Tag(name = "User Management", description = "User profiles, roles, and account status"),
                @Tag(name = "Customer Management", description = "Customer CRUD and profiles"),
                @Tag(name = "Meter Management", description = "Meter installation and lifecycle"),
                @Tag(name = "Meter Readings", description = "Capture and view meter readings"),
                @Tag(name = "Tariff Configuration", description = "Tariff versions, VAT, penalties, fixed charges"),
                @Tag(name = "Billing", description = "Generate and manage bills"),
                @Tag(name = "Payments", description = "Record partial and full payments"),
                @Tag(name = "Notifications", description = "Bill and payment notifications")
        }
)
@SecurityScheme(
        name         = "bearerAuth",
        type         = SecuritySchemeType.HTTP,
        scheme       = "bearer",
        bearerFormat = "JWT"
)
public class SwaggerConfig {
}
