package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.response.ChatResponse;

public interface GeminiService {
    ChatResponse chatWithGemini(String prompt);
}
