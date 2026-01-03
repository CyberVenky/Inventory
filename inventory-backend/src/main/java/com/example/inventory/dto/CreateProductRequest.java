package com.example.inventory.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
public class CreateProductRequest {
    @NotBlank
    private String name;

    private String category;

    @NotBlank
    private String sku;

    @NotNull
    @Min(0)
    private Double costPrice;

    @NotNull
    @Min(0)
    private Double sellingPrice;

    @NotNull
    @Min(0)
    private Double gstPercent;

    @NotNull
    @Min(0)
    private Integer stockQuantity;

    private Integer reorderLevel = 0;

    private String status = "ACTIVE";
}
