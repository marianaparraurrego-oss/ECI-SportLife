package edu.dosw.preparcial2.persistence.relational.repository;

import edu.dosw.preparcial2.core.model.Order;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findByUserId(String userId);
}
