package com.house.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "retailer_table")
@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class Retailer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    private String retailerName;
    private String retailerNumber;
    private String retailerAddress;
    private String retailerEmail;
    private String password;
    private LocalDateTime createdAt;
    private String retailerId;

    @OneToMany(mappedBy = "retailer", cascade = CascadeType.ALL)
    private List<Curtain> products;


}
