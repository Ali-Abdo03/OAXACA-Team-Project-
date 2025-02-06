package uk.ac.rhul.cs2810.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.rhul.cs2810.model.OrderItem;

/**
 * The {@code OrderItemRepository} interface is responsible for managing OrderItem entities and
 * provides CRUD operations. It extends JpaRepository which comes from the Spring Data JPA
 * dependency in {@code pom.xml}, allows smooth database interactions.
 *
 * @author Albert Gurung
 * @version 1.0
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

}
