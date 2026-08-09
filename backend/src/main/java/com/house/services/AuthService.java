package com.house.services;

import com.common_lib.utils.constants.Role;
import com.common_lib.utils.exception.InvalidCredentialException;
import com.common_lib.utils.exception.UserNotFoundException;
import com.common_lib.utils.logger.CustomLogger;
import com.common_lib.utils.security_utils.JwtUtils;
import com.house.dto.LoginRequest;
import com.house.dto.LoginResponse;
import com.house.dto.RegisterRequest;
import com.house.entity.UserEntity;
import com.house.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final CustomLogger log = CustomLogger.getLogger(AuthService.class);

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    //login method
    public LoginResponse login(LoginRequest request){
        UserEntity userByEmail = userRepository.findByEmail(request.getEmail());

        if (userByEmail == null) throw new UserNotFoundException("User not found with email: "+request.getEmail());
        if (!passwordEncoder.matches(request.getPassword(), userByEmail.getPassword())) throw new InvalidCredentialException("Password is wrong!!");

        String token = jwtUtils.generateToken(request.getEmail());
        LoginResponse response = new LoginResponse();
        response.setEmail(request.getEmail());
        response.setToken(token);
        log.info("User has logged in: {}",request.getEmail());
        return response;
    }

    //register method
    public boolean register(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())) return false;

        UserEntity user = UserEntity.builder()
                .email(request.getEmail())
                .age(request.getAge())
                .number(request.getNumber())
                .gender(request.getGender())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
        return true;
    }


}
