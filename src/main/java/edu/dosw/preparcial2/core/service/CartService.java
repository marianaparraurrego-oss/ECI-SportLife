package edu.dosw.preparcial2.core.service;
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository    cartRepository;
    private final ProductRepository  productRepository;

    public Cart addItem(String userId,
                        AddToCartRequest req) {

        // 1. Validar que el producto existe y está activo
        Product product = productRepository
                .findById(req.getProductId())
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));

        // 2. Validar stock disponible
        if (product.getStock() < req.getQuantity())
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Stock insuficiente");
        // 3. Obtener o crear carrito del usuario
        Cart cart = cartRepository
                .findByUserId(userId)
                .orElse(Cart.builder().userId(userId).build());

        // 4. Si el producto ya está en el carrito, sumar cantidad
        cart.getItems().stream()
                .filter(i -> i.getProductId()
                        .equals(req.getProductId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> {
                            item.setQuantity(
                                    item.getQuantity() + req.getQuantity());
                            item.setSubtotal(product.getPrice()
                                    .multiply(BigDecimal.valueOf(
                                            item.getQuantity())));
                        },
                        () -> cart.getItems().add(
                                CartItem.builder()
                                        .productId(product.getId())
                                        .name(product.getName())
                                        .unitPrice(product.getPrice())
                                        .quantity(req.getQuantity())
                                        .subtotal(product.getPrice()
                                                .multiply(BigDecimal.valueOf(
                                                        req.getQuantity())))
                                        .build())
                );

        cart.recalculateTotal();
        cart.setUpdatedAt(LocalDateTime.now());
        return cartRepository.save(cart);
    }

    public Cart getCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Carrito vacío"));
    }
    public void clearCart(String userId) {
        cartRepository.deleteByUserId(userId);
    }
}
