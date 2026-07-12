package com.shoptrack.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.shoptrack.model.Invoice;
import com.shoptrack.model.InvoiceItem;
import com.shoptrack.model.Product;
import com.shoptrack.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * InvoiceService — creates invoices, calculates GST, generates PDF.
 *
 * PDF is saved to invoice.output.dir on VM2.
 * Apache on VM1 serves it at https://shoptrack.local/invoices/INV-XXXX.pdf
 * (via Alias /invoices/ pointing to NFS mount or rsync target).
 */
@Service
@Transactional
public class InvoiceService {

    @Autowired private InvoiceRepository invoiceRepository;
    @Autowired private ProductService productService;

    @Value("${invoice.output.dir:/var/shoptrack/invoices}")
    private String outputDir;

    /**
     * Create a new invoice.
     * @param customerName  buyer name
     * @param customerGstin buyer GSTIN (nullable)
     * @param lineItems     map of productId → quantity
     */
    public Invoice createInvoice(String customerName, String customerGstin,
                                  Map<Long, Integer> lineItems) throws Exception {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setCustomerName(customerName);
        invoice.setCustomerGstin(customerGstin);

        BigDecimal subtotal  = BigDecimal.ZERO;
        BigDecimal gstTotal  = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : lineItems.entrySet()) {
            Long productId = entry.getKey();
            int  qty       = entry.getValue();

            Product p = productService.getProductById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

            // Deduct from stock
            productService.stockOut(productId, qty);

            // Calculate line totals
            BigDecimal lineBase = p.getUnitPrice().multiply(BigDecimal.valueOf(qty));
            BigDecimal lineGst  = lineBase.multiply(p.getGstRate())
                                          .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = lineBase.add(lineGst);

            InvoiceItem item = new InvoiceItem();
            item.setInvoice(invoice);
            item.setProduct(p);
            item.setQuantity(qty);
            item.setUnitPrice(p.getUnitPrice());
            item.setGstRate(p.getGstRate());
            item.setLineTotal(lineTotal);

            invoice.getItems().add(item);
            subtotal = subtotal.add(lineBase);
            gstTotal = gstTotal.add(lineGst);
        }

        invoice.setSubtotal(subtotal);
        invoice.setGstAmount(gstTotal);
        invoice.setTotalAmount(subtotal.add(gstTotal));

        // Save to DB first to get the ID
        invoice = invoiceRepository.save(invoice);

        // Generate PDF
        String pdfPath = generatePdf(invoice);
        invoice.setPdfPath(pdfPath);
        return invoiceRepository.save(invoice);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public List<Invoice> getRecentInvoices() {
        return invoiceRepository.findTop10ByOrderByCreatedAtDesc();
    }

    // ── PDF generation with iText 7 ──────────────────────────

    private String generatePdf(Invoice invoice) throws Exception {
        new File(outputDir).mkdirs();
        String filePath = outputDir + "/" + invoice.getInvoiceNumber() + ".pdf";

        PdfWriter   writer   = new PdfWriter(filePath);
        PdfDocument pdf      = new PdfDocument(writer);
        Document    document = new Document(pdf);

        // Header
        document.add(new Paragraph("SHOPTRACK")
            .setBold().setFontSize(20));
        document.add(new Paragraph("Inventory & Billing System")
            .setFontSize(10));
        document.add(new Paragraph("─".repeat(80)).setFontSize(8));

        // Invoice meta
        document.add(new Paragraph("Invoice No : " + invoice.getInvoiceNumber()));
        document.add(new Paragraph("Date       : " +
            invoice.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))));
        document.add(new Paragraph("Customer   : " + invoice.getCustomerName()));
        if (invoice.getCustomerGstin() != null) {
            document.add(new Paragraph("GSTIN      : " + invoice.getCustomerGstin()));
        }
        document.add(new Paragraph(" "));

        // Line items table
        Table table = new Table(UnitValue.createPercentArray(new float[]{4, 1, 2, 1, 2}))
            .setWidth(UnitValue.createPercentValue(100));
        table.addHeaderCell(new Cell().add(new Paragraph("Product").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Qty").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Unit Price").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("GST%").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Total").setBold()));

        for (InvoiceItem item : invoice.getItems()) {
            table.addCell(item.getProduct().getName());
            table.addCell(String.valueOf(item.getQuantity()));
            table.addCell("₹" + item.getUnitPrice());
            table.addCell(item.getGstRate() + "%");
            table.addCell("₹" + item.getLineTotal());
        }
        document.add(table);
        document.add(new Paragraph(" "));

        // Totals
        document.add(new Paragraph("Subtotal   : ₹" + invoice.getSubtotal()));
        document.add(new Paragraph("GST        : ₹" + invoice.getGstAmount()));
        document.add(new Paragraph("TOTAL      : ₹" + invoice.getTotalAmount())
            .setBold().setFontSize(14));

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Thank you for your business!").setItalic());

        document.close();
        return filePath;
    }

    private String generateInvoiceNumber() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        long   count = invoiceRepository.count() + 1;
        return String.format("INV-%s-%04d", year, count);
    }
}
