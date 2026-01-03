package com.example.inventory.service;

import com.example.inventory.model.LowStockAlert;
import com.example.inventory.model.User;
import com.example.inventory.repository.LowStockAlertRepository;
import com.example.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LowStockAlertService {

    @Autowired
    private LowStockAlertRepository lowStockAlertRepository;

    @Autowired
    private UserRepository userRepository;

    public Page<LowStockAlert> list(Pageable pageable) {
        return lowStockAlertRepository.findAll(pageable);
    }

    @Transactional
    public LowStockAlert acknowledge(Long id, String username) {
        LowStockAlert alert = lowStockAlertRepository.findById(id).orElseThrow(() -> new RuntimeException("Alert not found"));
        if (!alert.isAcknowledged()) {
            alert.setAcknowledged(true);
            alert.setAcknowledgedAt(LocalDateTime.now());
            userRepository.findByUsername(username).ifPresent(u -> alert.setAcknowledgedBy(u.getId()));
            lowStockAlertRepository.save(alert);
        }
        return alert;
    }
}
