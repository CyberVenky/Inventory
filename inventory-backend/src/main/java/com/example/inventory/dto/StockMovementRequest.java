package com.example.inventory.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class StockMovementRequest {
    @NotNull
    private Long productId;

    @NotNull
    private String movementType; // IN / OUT / ADJUSTMENT

    @NotNull
    @Min(1)
    private Integer quantity;

    private String referenceType;

    private Long referenceId;

    private String notes;
}
