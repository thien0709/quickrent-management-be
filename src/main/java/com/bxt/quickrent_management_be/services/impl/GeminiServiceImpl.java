package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.response.ChatResponse;
import com.bxt.quickrent_management_be.services.GeminiService;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class GeminiServiceImpl implements GeminiService {

    private final ObjectProvider<Client> clientProvider;
    private final String modelName;

    public GeminiServiceImpl(ObjectProvider<Client> clientProvider,
                             @Value("${gemini.model:gemini-2.5-flash}") String modelName) {
        this.clientProvider = clientProvider;
        this.modelName = modelName;
    }

    @Override
    public ChatResponse chatWithGemini(String prompt) {
        Client client = clientProvider.getIfAvailable();
        if (client == null) {
            return ChatResponse.error("Gemini AI chưa được cấu hình API key.");
        }
        try {
            log.info("Sending prompt to Gemini model: {}", modelName);

            String systemBrief = "Bạn là trợ lý trả lời NGẮN GỌN: tối đa 2 câu, ≤ 50 từ, đi thẳng trọng tâm.";
            String finalPrompt = systemBrief + "\n\nNgười dùng: " + prompt;

            GenerateContentConfig config = GenerateContentConfig.builder()
                    .maxOutputTokens(1024)
                    .temperature(0.3F)
                    .topP(0.9F)
                    .build();

            GenerateContentResponse response =
                    client.models.generateContent(modelName, finalPrompt, config);

            log.info("Gemini API Finish Reason: {}", response.finishReason());

            String resultText = Optional.ofNullable(response.text())
                    .orElse("AI did not provide a text response.");
            return ChatResponse.success(resultText, modelName);

        } catch (Exception e) {
            log.error("Error while calling Gemini API: {}", e.getMessage(), e);
            return ChatResponse.error("Không thể kết nối với AI. Vui lòng thử lại sau.");
        }
    }
}
