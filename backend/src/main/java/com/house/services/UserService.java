package com.house.services;


import com.common_lib.utils.constants.Gender;
import com.common_lib.utils.logger.CustomLogger;
import com.house.dto.ProfileDto;
import com.house.dto.UserDto;
import com.house.entity.UserEntity;
import com.house.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CustomLogger logger = CustomLogger.getLogger(UserService.class);

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean updateUser(UserDto userDto, String email){
        UserEntity user = userRepository.findByEmail(email);
        Set<Gender> allowedGenders = EnumSet.of(Gender.MALE, Gender.FEMALE, Gender.OTHERS);
        if (userDto.getName() != null && !userDto.getName().equalsIgnoreCase(user.getName())){
            user.setName(userDto.getName());
        }
        if (userDto.getEmail() != null && !userDto.getEmail().equalsIgnoreCase(user.getEmail())) {
            user.setEmail(userDto.getEmail());
        }

        if (userDto.getGender() != null && allowedGenders.contains(userDto.getGender()) && userDto.getGender() != user.getGender()) {
            user.setGender(userDto.getGender());
        }

        if (userDto.getAge() != user.getAge()) {
            user.setAge(userDto.getAge());
        }
        if (userDto.getNumber() != null && !userDto.getNumber().equalsIgnoreCase(user.getNumber())) {
            user.setNumber(userDto.getNumber());
        }
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        logger.info("Updated user: {}",user);
        return true;
    }
    public ProfileDto getUserByEmail(String email){
        UserEntity user = userRepository.findByEmail(email);
        return ProfileDto.builder()
                .name(user.getName())
                .email(user.getEmail())
                .age(user.getAge())
                .gender(user.getGender())
                .number(user.getNumber())
                .build();
    }
}
