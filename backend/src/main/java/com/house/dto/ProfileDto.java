package com.house.dto;

import com.common_lib.utils.constants.Gender;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class ProfileDto {
    private String name;
    private String email;
    private String number;
    private int age;
    private Gender gender;
}
