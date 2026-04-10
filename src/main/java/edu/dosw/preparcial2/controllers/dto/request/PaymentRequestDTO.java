package edu.dosw.preparcial2.controllers.dto.request;

import jakarta.validation.constraints.NotBlank;
@Data
public class PaymentRequestDTO {
    @NotBlank
    private String paymentMethod;
    private           String cardNumber;
    private           String cvv;
    private           String expiry;
}
