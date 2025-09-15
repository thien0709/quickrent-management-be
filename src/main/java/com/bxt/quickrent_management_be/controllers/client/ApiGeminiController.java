package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.PromptRequest;
import com.bxt.quickrent_management_be.dto.response.ChatResponse;
import com.bxt.quickrent_management_be.services.GeminiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat-gemini")
public class ApiGeminiController {

    private final GeminiService geminiService;

    public ApiGeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody PromptRequest request) {
        ChatResponse response = geminiService.chatWithGemini(request.getPrompt());
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.internalServerError().body(response);
    }
}
