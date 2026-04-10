package edu.dosw.preparcial2.persistence.relational.repository;
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    Page<Product> findByStatusAndCategory(
            ProductStatus status,
            Category category,
            Pageable pageable);

    Page<Product> findByStatusAndNameContainingIgnoreCase(
            ProductStatus status,
            String name,
            Pageable pageable);

    Page<Product> findByStatus(
            ProductStatus status,
            Pageable pageable);
}
