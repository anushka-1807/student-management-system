package com.cwm.studentmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Configuration
public class OpenApiConfig {

	private static final String SECURITY_SCHEME_NAME = "basicAuth";

	@Bean
	public OpenAPI studentManagementOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("Student Management System API")
						.version("v1")
						.description("REST API for managing students, courses, enrollments, and analytics. "
								+ "Use HTTP Basic authentication (Admin or Student credentials).")
						.contact(new Contact().name("Student Management System"))
						.license(new License().name("MIT License").url("https://opensource.org/licenses/MIT")))
				.addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
				.components(new Components()
						.addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
								.name(SECURITY_SCHEME_NAME)
								.type(SecurityScheme.Type.HTTP)
								.scheme("basic")));
	}

}
