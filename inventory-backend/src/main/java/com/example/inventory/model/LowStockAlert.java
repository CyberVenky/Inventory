package com.example.inventory.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "low_stock_alerts")
@Getter
@Setter
@NoArgsConstructor
public class LowStockAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer stockQuantity;

    private Integer reorderLevel;

    private String message;
    private boolean acknowledged = false;

    private Long acknowledgedBy;

    private LocalDateTime acknowledgedAt;

    private LocalDateTime createdAt = LocalDateTime.now();
}
