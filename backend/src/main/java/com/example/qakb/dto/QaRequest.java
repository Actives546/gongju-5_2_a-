package com.example.qakb.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QaRequest {
    
    @NotBlank(message = "问题不能为空")
    private String question;
    
    private int topK = 3;
}
