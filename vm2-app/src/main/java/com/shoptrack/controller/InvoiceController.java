package com.shoptrack.controller;

import com.shoptrack.model.Invoice;
import com.shoptrack.service.InvoiceService;
import com.shoptrack.service.StockAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * InvoiceController — REST API for invoice creation.
 *
 * Student curl tests:
 *   GET all:   curl http://localhost:8080/api/invoices
 *   GET recent: curl http://localhost:8080/api/invoices/recent
 *   POST:      curl -X POST http://localhost:8080/api/invoices \
 *                -H "Content-Type: application/json" \
 *                -d '{"customerName":"Ravi Kumar","customerGstin":"29AABCU9603R1ZX","items":{"1":2,"3":5}}'
 *   ALERT:     curl -X POST http://localhost:8080/api/alerts/trigger
 */
@RestController
@CrossOrigin(origins = "*")
public class InvoiceController {

    @Autowired private InvoiceService invoiceService;
    @Autowired private StockAlertService stockAlertService;

    @GetMapping("/api/invoices")
    public List<Invoice> getAll() {
        return invoiceService.getAllInvoices();
    }

    @GetMapping("/api/invoices/recent")
    public List<Invoice> getRecent() {
        return invoiceService.getRecentInvoices();
    }

    @PostMapping("/api/invoices")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        try {
            String customerName  = (String) body.get("customerName");
            String customerGstin = (String) body.get("customerGstin");
            @SuppressWarnings("unchecked")
            Map<String, Integer> rawItems = (Map<String, Integer>) body.get("items");
            Map<Long, Integer> lineItems = new java.util.HashMap<>();
            rawItems.forEach((k, v) -> lineItems.put(Long.parseLong(k), v));
            Invoice invoice = invoiceService.createInvoice(customerName, customerGstin, lineItems);
            return ResponseEntity.ok(invoice);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Manual alert trigger — useful for student testing without waiting for 08:00 cron
    @PostMapping("/api/alerts/trigger")
    public ResponseEntity<Map<String, String>> triggerAlert() {
        stockAlertService.triggerManually();
        return ResponseEntity.ok(Map.of("status", "Alert sent. Check /var/log/maillog on VM1."));
    }
}
