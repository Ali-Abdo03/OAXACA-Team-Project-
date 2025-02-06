package uk.ac.rhul.cs2810.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.ac.rhul.cs2810.model.MenuItem;

/**
 * Repository interface for managing menuitems utilities.
 */

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    // Custom queries can be added here if needed
}