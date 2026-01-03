package com.example.inventory.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String category;

    @Column(unique = true)
    private String sku;

    private Double costPrice = 0.0;

    private Double sellingPrice = 0.0;

    private Double gstPercent = 0.0;

    private Integer stockQuantity = 0;

    private Integer reorderLevel = 0;

    private String status = "ACTIVE";
}