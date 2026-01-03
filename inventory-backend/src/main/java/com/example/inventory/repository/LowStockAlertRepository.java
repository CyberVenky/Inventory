package com.example.inventory.repository;

import com.example.inventory.model.LowStockAlert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LowStockAlertRepository extends JpaRepository<LowStockAlert, Long> {
}
