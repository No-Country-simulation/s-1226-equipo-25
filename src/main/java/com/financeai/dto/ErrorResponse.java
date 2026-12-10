
package com.financeai.dto;

import lombok.Data;

@Data
public class ErrorResponse {
    private String error;
    private String mensaje;
    private String estado;
}
