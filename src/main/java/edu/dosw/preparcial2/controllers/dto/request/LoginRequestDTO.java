package edu.dosw.preparcial2.controllers.dto.request;
@Data
public class LoginRequestDTO {
    @NotBlank private String email;
    @NotBlank private String password;
}
