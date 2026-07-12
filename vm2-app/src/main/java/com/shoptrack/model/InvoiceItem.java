package com.shoptrack.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * InvoiceItem entity — one row per product in an invoice.
 * Maps to the 'invoice_items' table in MariaDB on VM3.
 *
 * lineTotal = (unitPrice * quantity) + GST
 */
@Entity
@Table(name = "invoice_items")
@Data
@NoArgsConstructor
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRate;

    // lineTotal = unitPrice * quantity * (1 + gstRate/100)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal lineTotal;
}
