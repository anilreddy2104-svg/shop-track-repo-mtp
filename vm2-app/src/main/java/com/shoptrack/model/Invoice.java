package com.shoptrack.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Invoice entity — maps to the 'invoices' table in MariaDB on VM3.
 *
 * Each invoice has:
 *   - One or more InvoiceItem rows (line items)
 *   - GST calculated per line (gstRate from each Product)
 *   - A generated PDF stored at invoice.output.dir on VM2
 *     (served via Apache on VM1 at /invoices/INV-XXXX.pdf)
 */
@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @Column(nullable = false, length = 200)
    private String customerName;

    @Column(length = 20)
    private String customerGstin;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal gstAmount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    // Path to the generated PDF on disk
    // e.g. /var/shoptrack/invoices/INV-2024-0001.pdf
    @Column(length = 500)
    private String pdfPath;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    // One invoice has many line items (cascade = save items with invoice)
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<InvoiceItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
