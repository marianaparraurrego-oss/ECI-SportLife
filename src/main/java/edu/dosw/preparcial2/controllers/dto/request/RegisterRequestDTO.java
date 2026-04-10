package edu.dosw.preparcial2.controllers.dto.request;

@Data

public class RegisterRequestDTO {
    @NotBlank @Size(min = 2)
    private String name;

    @NotBlank @Email
    private String email;

    @NotBlank @Size(min = 8)
    private String password;
}
