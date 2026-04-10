package edu.dosw.preparcial2.controllers;
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Productos")
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Page<Product>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String name,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(
                productService.getProducts(category, name, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> detail(
            @PathVariable String id) {
        return ResponseEntity.ok(productService.getById(id));
    }
}
