package com.networkally.recruiter.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Network Ally Recruiter Backend API")
                        .description("Recruiter dashboard, team, candidates, jobs, reports, and bulk upload APIs")
                        .version("1.0.0"));
    }
}
