package com.example.demo;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI blogManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BUS TICKET RESERVATION MANAGEMENT SYSTEM")
                        .description("API documentation for BUS TICKET RESERVATION Management System with JWT Security")
                        .version("1.0.0")
                        .contact(new Contact().name("Venky").email("venkareddygudibandi25@gmail.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org"))
                )
                // ✅ Apply JWT security globally
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth",
                                new SecurityScheme()
                                        .name("Authorization")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}

