package com.example.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String category;
    private String sku;
    private Double costPrice;
    private Double sellingPrice;
    private Double gstPercent;
    private Integer stockQuantity;
    private Integer reorderLevel;
    private String status;
}
