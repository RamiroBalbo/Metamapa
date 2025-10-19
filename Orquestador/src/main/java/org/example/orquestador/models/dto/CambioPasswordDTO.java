package org.example.orquestador.models.dto;

import lombok.Data;

@Data
public class CambioPasswordDTO {
    String username;
    String pastPassword;
    String newPassword;
}
