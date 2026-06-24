package com.example.Backend.ProductCatalog.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ProductVariant")
public class ProductVariant {

    public ProductVariant() {}

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "variant_id")
    private Long variantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "attribute")
    private String attribute;

    @Column(name = "attribute_value")
    private String attributeValue;

    @Column(name = "price")
    private Integer price;

    @Column(name = "sku")
    private String sku;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
    }
}
