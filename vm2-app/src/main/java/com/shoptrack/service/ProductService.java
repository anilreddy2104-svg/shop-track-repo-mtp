package com.shoptrack.service;

import com.shoptrack.model.Product;
import com.shoptrack.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * ProductService — business logic for product and stock management.
 *
 * Responsibilities:
 *   - CRUD operations for products
 *   - Stock IN / OUT movements
 *   - Low-stock queries (used by StockAlertService)
 */
@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Value("${alert.stock.threshold:10}")
    private int lowStockThreshold;

    // ── CRUD ─────────────────────────────────────────────────

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Optional<Product> getProductBySku(String sku) {
        return productRepository.findBySku(sku);
    }

    public Product createProduct(Product product) {
        if (productRepository.findBySku(product.getSku()).isPresent()) {
            throw new IllegalArgumentException("SKU already exists: " + product.getSku());
        }
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updated) {
        Product existing = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setUnitPrice(updated.getUnitPrice());
        existing.setGstRate(updated.getGstRate());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // ── Stock movements ───────────────────────────────────────

    /**
     * Increase stock (goods received).
     * @param id       product ID
     * @param quantity quantity to add (must be positive)
     */
    public Product stockIn(Long id, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        Product p = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        p.setQuantity(p.getQuantity() + quantity);
        return productRepository.save(p);
    }

    /**
     * Decrease stock (goods sold or consumed).
     * @param id       product ID
     * @param quantity quantity to remove (must be positive and <= current stock)
     */
    public Product stockOut(Long id, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        Product p = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        if (p.getQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock. Available: " + p.getQuantity());
        }
        p.setQuantity(p.getQuantity() - quantity);
        return productRepository.save(p);
    }

    // ── Low-stock query ───────────────────────────────────────

    /**
     * Returns all products whose quantity is below the configured threshold.
     * Called by StockAlertService every morning at 08:00.
     */
    public List<Product> getLowStockProducts() {
        return productRepository.findByQuantityLessThan(lowStockThreshold);
    }

    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
}
