package uk.ac.rhul.cs2810.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.rhul.cs2810.model.Order;

/**
 * The {@code OrderRepository}interface is responsible for managing Order entities using Spring Data
 * JPA which provides CRUD operations. It extends JpaRepository which comes from the Spring Data JPA
 * dependency in {@code pom.xml}, allows smooth database interactions.
 *
 * @author Albert Gurung
 * @version 1.0
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

}
