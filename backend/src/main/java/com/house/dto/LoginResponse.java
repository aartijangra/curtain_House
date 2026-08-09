package com.house.dto;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class LoginResponse {
    private String email;
    private String token;
}
