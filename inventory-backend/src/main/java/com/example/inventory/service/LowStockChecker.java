package com.example.inventory.service;

import com.example.inventory.model.LowStockAlert;
import com.example.inventory.model.Product;
import com.example.inventory.repository.LowStockAlertRepository;
import com.example.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LowStockChecker {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private LowStockAlertRepository lowStockAlertRepository;

    // Run daily at 8am
    @Scheduled(cron = "0 0 8 * * ?")
    public void checkLowStock() {
        List<Product> products = productRepository.findAll();
        for (Product p : products) {
            if (p.getStockQuantity() <= p.getReorderLevel()) {
                LowStockAlert alert = new LowStockAlert();
                alert.setProduct(p);
                alert.setStockQuantity(p.getStockQuantity());
                alert.setReorderLevel(p.getReorderLevel());
                alert.setMessage("Low stock for SKU=" + p.getSku());
                lowStockAlertRepository.save(alert);
                // also log
                System.out.println("[LowStock] " + alert.getMessage());
            }
        }
    }
}
