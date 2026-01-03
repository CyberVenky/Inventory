package com.example.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class InvoiceDetailResponse {
    private Long id;
    private String invoiceNumber;
    private LocalDate invoiceDate;
    private Double subtotal;
    private Double totalGst;
    private Double discountAmount;
    private Double totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private List<InvoiceItemDetail> items;

    @Getter
    @AllArgsConstructor
    public static class InvoiceItemDetail {
        private Long id;
        private Long productId;
        private String productName;
        private Integer qty;
        private Double unitPrice;
        private Double cgstAmount;
        private Double sgstAmount;
        private Double totalAmount;
    }
}
