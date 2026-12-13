package com.bxt.quickrent_management_be.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class PromptRequest {
    @NotBlank(message = "Prompt không được để trống")
    @Size(max = 4000, message = "Prompt không được vượt quá 4000 ký tự")
    private String prompt;
}

