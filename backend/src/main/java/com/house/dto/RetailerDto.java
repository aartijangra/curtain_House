package com.house.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.house.entity.Curtain;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;


import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@Data
public class RetailerDto {

    @NotBlank(message = "Retailer name is required")
    @Size(max = 100, message = "Retailer name must be at most 100 characters")
    private String retailerName;

    @NotBlank(message = "Retailer number is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Retailer number must be 10–15 digits")
    private String retailerNumber;

    @NotBlank(message = "Retailer address is required")
    @Size(max = 255, message = "Address must be at most 255 characters")
    private String retailerAddress;

    @NotBlank(message = "Retailer email is required")
    @Email(message = "Invalid email format")
    @Size(max = 80, message = "Email must be at most 80 characters")
    private String retailerEmail;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 23, message = "Password must be 6–623 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!_()\\[\\]{}|:;,.?/~`-]).{6,23}$",
            message = "Password must contain upper, lower, digit, and special character")
    private String password;

    private List<@NotNull(message = "Product id cannot be null") Curtain> product;

    private String retailerId;
    private LocalDateTime createdAt;
}




