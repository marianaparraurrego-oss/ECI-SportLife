package edu.dosw.preparcial2.controllers.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
public class AddToCartRequestDTO {
    @NotBlank
    private String  productId;
    @Min(1)    private Integer quantity;
}
