package com.shoptrack.controller;

import com.shoptrack.model.Product;
import com.shoptrack.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * ProductController — REST API for product and stock management.
 * Base URL: /api/products
 *
 * Student curl tests:
 *   GET all:    curl http://localhost:8080/api/products
 *   GET one:    curl http://localhost:8080/api/products/1
 *   GET low:    curl http://localhost:8080/api/products/low-stock
 *   POST:       curl -X POST http://localhost:8080/api/products \
 *                 -H "Content-Type: application/json" \
 *                 -d '{"sku":"SKU010","name":"Stapler","unitPrice":199.00,"quantity":30,"gstRate":12.0}'
 *   STOCK IN:   curl -X PATCH http://localhost:8080/api/products/1/stock-in \
 *                 -H "Content-Type: application/json" -d '{"quantity":20}'
 *   STOCK OUT:  curl -X PATCH http://localhost:8080/api/products/1/stock-out \
 *                 -H "Content-Type: application/json" -d '{"quantity":5}'
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public List<Product> getAll() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        return productService.getProductById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<Product> search(@RequestParam String name) {
        return productService.searchProducts(name);
    }

    @GetMapping("/low-stock")
    public List<Product> getLowStock() {
        return productService.getLowStockProducts();
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody Product product) {
        try {
            return ResponseEntity.ok(productService.createProduct(product));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id,
                                           @Valid @RequestBody Product product) {
        try {
            return ResponseEntity.ok(productService.updateProduct(id, product));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/stock-in")
    public ResponseEntity<Product> stockIn(@PathVariable Long id,
                                            @RequestBody Map<String, Integer> body) {
        try {
            return ResponseEntity.ok(productService.stockIn(id, body.get("quantity")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}/stock-out")
    public ResponseEntity<Product> stockOut(@PathVariable Long id,
                                             @RequestBody Map<String, Integer> body) {
        try {
            return ResponseEntity.ok(productService.stockOut(id, body.get("quantity")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
