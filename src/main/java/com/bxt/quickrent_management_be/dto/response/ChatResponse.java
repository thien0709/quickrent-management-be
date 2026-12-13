package com.bxt.quickrent_management_be.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private boolean success;
    private String message;
    private String model;

    public static ChatResponse success(String message, String model) {
        return new ChatResponse(true, message, model);
    }

    public static ChatResponse error(String message) {
        return new ChatResponse(false, message, null);
    }
}