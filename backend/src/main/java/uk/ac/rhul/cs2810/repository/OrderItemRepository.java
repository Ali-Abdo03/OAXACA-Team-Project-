package uk.ac.rhul.cs2810.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.rhul.cs2810.model.OrderItem;

/**
 * Repository interface for OrderItem entities. Provides methods for CRUD operations on OrderItem
 * entities.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
  // Spring Data JPA will automatically implement basic CRUD operations
}

