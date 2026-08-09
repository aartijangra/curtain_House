package com.house.dto;


import com.common_lib.utils.constants.Gender;
import com.common_lib.utils.constants.Role;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Setter
@Getter
public class UserDto {
        private Long id;
        private String name;
        private String email;
        private String number;
        private int age;
        private Gender gender;
        private Role role;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Optional: Include cart/wishlist/order summary if needed
        // private int totalOrders;
        // private boolean hasCart;
        // private boolean hasWishlist;
}
