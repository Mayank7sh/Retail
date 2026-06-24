package com.example.Backend.ProductCatalog.model;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Product")
public class Product {

    public Product() {}
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "name")
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "Category_id", nullable = false)
    private Category category;

    @Column(name = "brand")
    private String brand;

    @Column(name = "description")
    private String description;

    @Column(name = "basePrice")
    public Integer basePrice;

    @Column(name = "SKU")
    private Long SKU;

    @Enumerated(EnumType.STRING)
    private ProductEnum status;
}
