package com.house.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(name = "curtains")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Curtain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "curtain_code", unique = true, nullable = false)
    private String curtainCode;

    private String name;

    @Column(length = 2000)
    private String description;

    private BigDecimal price;

    private String material;
    private String color;
    private String size;

    private String imageUrl;

    private int stockQuantity;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "retailer_id")
    private Retailer retailer;

    @PrePersist
    public void prePersist() {
        if (curtainCode == null) {
            curtainCode = UUID.randomUUID().toString();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}



