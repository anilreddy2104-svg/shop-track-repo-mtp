package com.shoptrack.repository;

import com.shoptrack.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * InvoiceRepository — Spring Data JPA repository for Invoice entity.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByCustomerNameContainingIgnoreCase(String name);

    // Find the latest N invoices (for dashboard)
    List<Invoice> findTop10ByOrderByCreatedAtDesc();
}
