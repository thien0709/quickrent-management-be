package com.bxt.quickrent_management_be.configs;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class GeminiConfig {

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Bean
    @ConditionalOnExpression("!'${gemini.api.key:}'.trim().isEmpty()")
    public Client geminiClient() {
        return Client.builder()
                .apiKey(apiKey)
                .httpOptions(HttpOptions.builder().apiVersion("v1").timeout(120).build())
                .build();
    }

}
