package com.example.Backend.OrderManagement.OrderManagement.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.DecimalMin;
import com.example.Backend.OrderManagement.OrderManagement.enums.OrderItemStatus;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "order_item")
@Data
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long orderItemId;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    @JsonBackReference
    private Order order;

    @Column(name = "product_variant_id", nullable = false)
    private Long productVariantId;

    @Min(1)
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @DecimalMin("0.0")
    @Column(name = "unit_price", nullable = false)
    private Double unitPrice;

    @Column(name = "line_total", nullable = false)
    private Double lineTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OrderItemStatus status;

}

