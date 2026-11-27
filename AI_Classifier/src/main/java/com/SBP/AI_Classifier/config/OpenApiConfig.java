package com.SBP.AI_Classifier.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI classifierOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Ticket Classifier Service")
                        .description("AI-powered support ticket classification API: Intent, Sentiment, Priority, and Team Routing")
                        .version("1.0"));
    }
}
