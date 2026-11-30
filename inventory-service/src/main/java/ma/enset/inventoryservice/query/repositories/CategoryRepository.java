package ma.enset.inventoryservice.query.repositories;

import ma.enset.inventoryservice.query.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, String> {
    List<Category> findByNameContainingIgnoreCase(String keyword);
}
