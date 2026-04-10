package edu.dosw.preparcial2.controllers;
@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Carrito")
public class CartController {
    private final CartService cartService;

    @PostMapping("/items")
    public ResponseEntity<Cart> addItem(
            @Valid @RequestBody AddToCartRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                cartService.addItem(userDetails.getUsername(), req));
    }

    @GetMapping
    public ResponseEntity<Cart> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                cartService.getCart(userDetails.getUsername()));
    }
}
