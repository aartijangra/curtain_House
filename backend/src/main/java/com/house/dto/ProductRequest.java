package com.house.dto;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

@Data
@Builder
public class ProductRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed {max} characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed {max} characters")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Price must be at least {value}")
    @Digits(integer = 10, fraction = 2, message = "Price must have up to {integer} digits and {fraction} decimals")
    private BigDecimal price;

    @NotBlank(message = "Material is required")
    @Size(max = 50, message = "Material must not exceed {max} characters")
    private String material;

    @NotBlank(message = "Color is required")
    @Size(max = 30, message = "Color must not exceed {max} characters")
    private String color;

    @NotBlank(message = "Size is required")
    @Size(max = 15, message = "Size must not exceed {max} characters")
    @Pattern(regexp = "^(XS|S|M|L|XL|XXL|\\d{2,4}x\\d{2,4}(cm|in))$", message = "Size must be like 'M' or '200x300cm'\nExample of size pattern: S, M, L, XL, 200x300cm, etc")
    private String size;

    @URL(message = "Image URL must be a valid URL")
    @Size(max = 2048, message = "Image URL must not exceed {max} characters")
    private String imageUrl;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;
    @NotBlank
    private String retailerId;

}
