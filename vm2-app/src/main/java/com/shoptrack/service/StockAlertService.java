package com.shoptrack.service;

import com.shoptrack.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * StockAlertService — sends a daily low-stock email alert via Postfix on VM1.
 *
 * The @Scheduled cron fires every day at 08:00.
 * Requires @EnableScheduling on ShoptrackApplication.
 *
 * Mail flow:
 *   This service → JavaMailSender → Postfix on VM1:25 → Gmail relay → recipient
 */
@Service
public class StockAlertService {

    @Autowired private ProductService productService;
    @Autowired private JavaMailSender mailSender;

    @Value("${alert.email.to:manager@shoptrack.local}")
    private String alertTo;

    @Value("${alert.email.from:shoptrack-alerts@shoptrack.local}")
    private String alertFrom;

    @Value("${alert.stock.threshold:10}")
    private int threshold;

    /**
     * Scheduled daily at 08:00. Finds all low-stock products and sends one
     * summary email. Does nothing if all products are well-stocked.
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void sendDailyLowStockAlert() {
        List<Product> lowStock = productService.getLowStockProducts();
        if (lowStock.isEmpty()) return;

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(alertFrom);
        msg.setTo(alertTo);
        msg.setSubject("[ShopTrack] Low Stock Alert — " + lowStock.size() + " item(s) need reorder");
        msg.setText(buildEmailBody(lowStock));
        mailSender.send(msg);
        System.out.println("[StockAlert] Alert sent for " + lowStock.size() + " low-stock items.");
    }

    /**
     * Manual trigger endpoint (useful for testing without waiting for 08:00).
     * Called by AlertController at POST /api/alerts/trigger
     */
    public void triggerManually() {
        sendDailyLowStockAlert();
    }

    private String buildEmailBody(List<Product> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("ShopTrack — Daily Low Stock Report\n");
        sb.append("Threshold: ").append(threshold).append(" units\n\n");
        sb.append("Items requiring reorder:\n");
        sb.append("─".repeat(50)).append("\n");
        for (Product p : items) {
            sb.append(String.format("  %-10s %-30s Stock: %d\n",
                p.getSku(), p.getName(), p.getQuantity()));
        }
        sb.append("─".repeat(50)).append("\n");
        sb.append("Please log in to ShopTrack to update stock levels.\n");
        sb.append("https://shoptrack.local/\n");
        return sb.toString();
    }
}
