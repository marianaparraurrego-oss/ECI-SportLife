package edu.dosw.preparcial2.core.service;
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getProducts(
            String category, String name,
            Pageable pageable) {

        if (category != null) {
            return productRepository
                    .findByStatusAndCategory(
                            ProductStatus.ACTIVE,
                            Category.valueOf(category.toUpperCase()),
                            pageable);
        }
        if (name != null) {
            return productRepository
                    .findByStatusAndNameContainingIgnoreCase(
                            ProductStatus.ACTIVE, name, pageable);
        }
        return productRepository
                .findByStatus(ProductStatus.ACTIVE, pageable);
    }

    public Product getById(String id) {
        return productRepository.findById(id)
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }