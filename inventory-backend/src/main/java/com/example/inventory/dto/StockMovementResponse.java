package com.example.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class StockMovementResponse {
    private Long id;
    private Long productId;
    private String movementType;
    private Integer quantity;
    private String referenceType;
    private Long referenceId;
    private String notes;
    private Long performedById;
    private LocalDateTime createdAt;
}
