package com.shoptrack.repository;

import com.shoptrack.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * ProductRepository — Spring Data JPA repository for Product entity.
 * Spring auto-generates SQL for all standard CRUD methods.
 * Custom query methods use method-name conventions or @Query.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find product by SKU (unique)
    Optional<Product> findBySku(String sku);

    // Find all products in a category
    List<Product> findByCategory(String category);

    // Find products whose stock is below a given threshold
    // Used by StockAlertService for the daily email alert
    List<Product> findByQuantityLessThan(int threshold);

    // Find products whose stock is exactly zero
    @Query("SELECT p FROM Product p WHERE p.quantity = 0")
    List<Product> findOutOfStock();

    // Search products by name (case-insensitive, partial match)
    List<Product> findByNameContainingIgnoreCase(String name);
}
