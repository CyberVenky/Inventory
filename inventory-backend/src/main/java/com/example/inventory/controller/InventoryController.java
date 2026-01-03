package com.example.inventory.controller;

import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.model.StockMovement;
import com.example.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/movements")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<Page<StockMovementResponse>> movements(@RequestParam(required = false) Long productId, Pageable pageable) {
        Page<StockMovementResponse> resp = inventoryService.getMovements(productId, pageable).map(m -> new StockMovementResponse(m.getId(), m.getProduct().getId(), m.getMovementType(), m.getQuantity(), m.getReferenceType(), m.getReferenceId(), m.getNotes(), m.getPerformedBy() == null ? null : m.getPerformedBy().getId(), m.getCreatedAt()));
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/movement")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<StockMovementResponse> record(@Valid @RequestBody StockMovementRequest req, Authentication auth) {
        String username = auth == null ? null : auth.getName();
        StockMovement m = inventoryService.recordMovement(req, username);
        StockMovementResponse resp = new StockMovementResponse(m.getId(), m.getProduct().getId(), m.getMovementType(), m.getQuantity(), m.getReferenceType(), m.getReferenceId(), m.getNotes(), m.getPerformedBy() == null ? null : m.getPerformedBy().getId(), m.getCreatedAt());
        return ResponseEntity.ok(resp);
    }
}
