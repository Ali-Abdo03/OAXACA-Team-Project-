package uk.ac.rhul.cs2810.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import uk.ac.rhul.cs2810.model.UserRegistration;

/**
 * The {@code RegistrationRepository} interface is responsible for managing UserRegistration
 * entities and provides CRUD operations. It extends JpaRepository which comes from the Spring Data
 * JPA dependency, allowing smooth database interactions.
 *
 * @author Albert Gurung
 * @version 1.0
 */

@Repository
public interface UserRegistrationRepository extends JpaRepository<UserRegistration, Long> {
	 /**
     * Find a user by their username.
     *
     * @param userName the username to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<UserRegistration> findByUserName(String userName);

}
