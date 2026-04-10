package edu.dosw.preparcial2.core.model;

import lombok.*;
import org.springframework.data.annotation.Id;

@Document(collection = "carts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cart {

    @Id
    private String id;

    private String userId; // referencia al User de PostgreSQL

    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    @Builder.Default
    private BigDecimal total = BigDecimal.ZERO;

    private LocalDateTime updatedAt;
    public void recalculateTotal() {
        this.total = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

// ---- Subdocumento embebido (misma carpeta) ----
// model/CartItem.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private String     productId;
    private String     name;
    private BigDecimal unitPrice;
    private Integer    quantity;
    private BigDecimal subtotal;
    private String     imageUrl;
}