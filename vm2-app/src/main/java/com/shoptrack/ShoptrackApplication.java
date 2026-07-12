package com.shoptrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ShopTrack — Inventory and Billing System
 * RHEL 9 Capstone Project
 *
 * Entry point for the Spring Boot application.
 *
 * @EnableScheduling activates the @Scheduled annotation used in
 * StockAlertService to send daily low-stock emails at 08:00.
 */
@SpringBootApplication
@EnableScheduling
public class ShoptrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShoptrackApplication.class, args);
    }
}
