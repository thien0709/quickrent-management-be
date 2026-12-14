package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.dto.request.PromptRequest;
import com.bxt.quickrent_management_be.dto.response.ChatResponse;
import com.bxt.quickrent_management_be.services.GeminiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat-gemini")
@RequiredArgsConstructor
public class ApiGeminiController {

    private final GeminiService geminiService;

    @PostMapping
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@RequestBody @Valid PromptRequest request) {
        ChatResponse response = geminiService.chatWithGemini(request.getPrompt());
        if (response.isSuccess()) {
            return ResponseEntity.ok(ApiResponse.ok(response));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<ChatResponse>builder()
                        .success(false)
                        .code("AI_ERROR")
                        .message(response.getMessage() != null ? response.getMessage() : "Gemini service error")
                        .data(response)
                        .timestamp(java.time.Instant.now())
                        .build());
    }
}
