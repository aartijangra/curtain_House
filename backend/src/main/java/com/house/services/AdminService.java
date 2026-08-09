package com.house.services;

import com.common_lib.utils.exception.ExceptionGeneric;
import com.common_lib.utils.exception.InvalidCredentialException;
import com.common_lib.utils.exception.UserNotFoundException;
import com.common_lib.utils.logger.CustomLogger;
import com.common_lib.utils.security_utils.JwtUtils;
import com.house.dto.LoginRequest;
import com.house.dto.LoginResponse;
import com.house.dto.RetailerDto;
import com.house.dto.UserDto;
import com.house.entity.Admin;
import com.house.entity.Retailer;
import com.house.entity.UserEntity;
import com.house.repository.AdminRepository;
import com.house.repository.RetailerRepository;
import com.house.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {


    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final JwtUtils jwtUtils;
    private final RetailerRepository retailerRepository;
    private final CustomLogger log = CustomLogger.getLogger(AuthService.class);



    public LoginResponse login(LoginRequest request) {
        Admin byUsername = adminRepository.findByUsername(request.getEmail());
        if (byUsername == null) throw new ExceptionGeneric("No admin found with this username: "+request.getEmail(), HttpStatus.NOT_FOUND.value());
        if(!byUsername.getPassword().equals(request.getPassword())) throw new InvalidCredentialException("Incorrect Password!!!");

        String token = jwtUtils.generateToken(request.getEmail());
        LoginResponse response = new LoginResponse();
        response.setEmail(request.getEmail());
        response.setToken(token);
        log.info("Admin has logged in: {}",request.getEmail());
        return response;
    }


    public List<UserDto> allUsers(){
        List<UserEntity> allUser = userRepository.findAll();

        return allUser.stream()
                .map(user -> UserDto.builder()
                        .email(user.getEmail())
                        .id(user.getId())
                        .name(user.getName())
                        .role(user.getRole())
                        .gender(user.getGender())
                        .age(user.getAge())
                        .number(user.getNumber())
                        .createdAt(user.getCreatedAt())
                        .updatedAt(user.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    public List<RetailerDto> allRetailer(){
        List<Retailer> retailerList = retailerRepository.findAll();
        return retailerList.stream()
                .map(retailer -> RetailerDto.builder()
                        .retailerId(retailer.getRetailerId())
                        .retailerEmail(retailer.getRetailerEmail())
                        .retailerNumber(retailer.getRetailerNumber())
                        .retailerAddress(retailer.getRetailerAddress())
                        .retailerName(retailer.getRetailerName())
                        .product(retailer.getProducts())
                        .createdAt(retailer.getCreatedAt())
                        .build()
                ).toList();
    }

    public boolean deleteUser(long user_id){
        userRepository.findById(user_id)
                .orElseThrow(() -> new UserNotFoundException("No user found with this id: " + user_id));

        userRepository.deleteById(user_id);
        return true;
    }

    public boolean deleteRetailer(String retailer_id){
        Retailer byRetailerId = retailerRepository.findRetailerByRetailerId(retailer_id);
        if (byRetailerId == null) throw new UserNotFoundException("No retailer found with this id: "+retailer_id);
        retailerRepository.delete(byRetailerId);
        return true;
    }

}

