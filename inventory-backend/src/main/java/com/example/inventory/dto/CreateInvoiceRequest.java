package com.example.inventory.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
public class CreateInvoiceRequest {
    private Long customerId;

    @NotNull
    private List<InvoiceItemRequest> items;

    private Double discountAmount = 0.0; // flat discount for simplicity
}
