package com.example.inventory.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class InvoiceItemRequest {
    @NotNull
    private Long productId;

    @NotNull
    @Min(1)
    private Integer qty;

    @NotNull
    private Double unitPrice;

    private Double discountPercent = 0.0;
}
