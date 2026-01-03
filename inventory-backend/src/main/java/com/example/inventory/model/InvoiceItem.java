package com.example.inventory.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "invoice_items")
@Getter
@Setter
@NoArgsConstructor
public class InvoiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer qty;
    private Double unitPrice;
    private Double discountPercent = 0.0;
    private Double gstPercent = 0.0;
    private Double cgstAmount = 0.0;
    private Double sgstAmount = 0.0;
    private Double igstAmount = 0.0;
    private Double totalAmount = 0.0;
}
