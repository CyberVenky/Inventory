package com.example.inventory.controller;

import com.example.inventory.model.LowStockAlert;
import com.example.inventory.service.LowStockAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alerts")
public class LowStockAlertController {

    @Autowired
    private LowStockAlertService lowStockAlertService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<Page<LowStockAlert>> list(Pageable pageable) {
        return ResponseEntity.ok(lowStockAlertService.list(pageable));
    }

    @PutMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<LowStockAlert> acknowledge(@PathVariable Long id, Authentication auth) {
        String username = auth.getName();
        return ResponseEntity.ok(lowStockAlertService.acknowledge(id, username));
    }
}
