package uk.ac.rhul.cs2810.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.rhul.cs2810.model.UserRegistration;

/**
 * The {@code RegistrationRepository} interface is responsible for managing UserRegistration
 * entities and provides CRUD operations. It extends JpaRepository which comes from the Spring Data
 * JPA dependency, allowing smooth database interactions.
 *
 * @author Albert Gurung
 * @version 1.0
 */

public interface UserRegistrationRepository extends JpaRepository<UserRegistration, Long> {

}
