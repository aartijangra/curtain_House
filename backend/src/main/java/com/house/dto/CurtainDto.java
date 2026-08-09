package com.house.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public class CurtainDto {
    private String curtainCode;
    private String name;
    private String description;
    private BigDecimal price;
    private String material;
    private String color;
    private String size;
    private String imageUrl;
    private String retailerName;
}
