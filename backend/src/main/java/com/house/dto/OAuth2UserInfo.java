package com.house.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OAuth2UserInfo {
    private String email;
    private String name;
    private String provider;
}