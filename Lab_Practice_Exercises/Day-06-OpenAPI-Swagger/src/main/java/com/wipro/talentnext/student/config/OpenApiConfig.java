package com.wipro.talentnext.student.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Student Management REST API",
                version = "1.0.0",
                description = "Wipro TalentNext Day-06 OpenAPI/Swagger documentation for Student CRUD APIs",
                contact = @Contact(name = "Wipro TalentNext", email = "talentnext@example.com")
        )
)
public class OpenApiConfig {
}
