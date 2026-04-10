package edu.dosw.preparcial2.core.service;
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository   orderRepository;
    private final CartRepository    cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository    userRepository;

    @Transactional
    public Order checkout(String userId,
                          PaymentRequest req) {

        // 1. Obtener carrito
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Carrito vacío"));

        if (cart.getItems().isEmpty())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El carrito está vacío");

        User user = userRepository.findById(userId)
                .orElseThrow();

        // 2. Construir items y re-validar stock
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : cart.getItems()) {
            Product p = productRepository
                    .findById(ci.getProductId())
                    .orElseThrow();
            if (p.getStock() < ci.getQuantity())
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente: " + p.getName());

            orderItems.add(OrderItem.builder()
                    .product(p)
                    .quantity(ci.getQuantity())
                    .unitPrice(ci.getUnitPrice())
                    .subtotal(ci.getSubtotal())
                    .build());
        }
        // 3. Crear la orden
        Order order = Order.builder()
                .user(user)
                .items(orderItems)
                .total(cart.getTotal())
                .paymentMethod(req.getPaymentMethod())
                .build();
        orderItems.forEach(i -> i.setOrder(order));

        // 4. Simular pasarela de pago
        boolean paymentApproved = simulatePayment();

        if (paymentApproved) {
            order.setStatus(OrderStatus.PAID);
            order.setTransactionId("TRX-" +
                    System.currentTimeMillis());
            // 5. Descontar stock
            orderItems.forEach(i -> {
                Product p = i.getProduct();
                p.setStock(p.getStock() - i.getQuantity());
                productRepository.save(p);
            });
            // 6. Limpiar carrito
            cartRepository.deleteByUserId(userId);
        } else {
            order.setStatus(OrderStatus.REJECTED);
        }

        return orderRepository.save(order);
    }

    private boolean simulatePayment() {
        // En producción: integrar pasarela real
        return Math.random() > 0.2; // 80% aprobado
    }
}
