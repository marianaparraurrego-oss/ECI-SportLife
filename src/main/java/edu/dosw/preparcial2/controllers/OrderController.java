package edu.dosw.preparcial2.controllers;
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Órdenes y Pagos")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> checkout(
            @Valid @RequestBody PaymentRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {
        Order order = orderService.checkout(
                userDetails.getUsername(), req);
        int status = order.getStatus() == OrderStatus.PAID
                ? 201 : 402;
        return ResponseEntity.status(status).body(order);
    }
}
