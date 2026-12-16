package com.financeai.dto;

import java.util.Map;
import lombok.Data;

@Data
public class ErrorResponse {

    private int status;
    private String error;
    private String message;
    private Map<String, String> details;

    public ErrorResponse(
            int status,
            String error,
            String message,
            Map<String, String> details) {

        this.status = status;
        this.error = error;
        this.message = message;
        this.details = details;
    }
}