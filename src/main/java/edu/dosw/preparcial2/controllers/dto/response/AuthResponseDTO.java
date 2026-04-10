package edu.dosw.preparcial2.controllers.dto.response;

import lombok.*;

@Data
@Builder
public class AuthResponseDTO {
    private String  accessToken;
    private String  tokenType;
    private Long    expiresIn;
    private String  userId;
}
