package com.house.services;

import com.common_lib.utils.exception.ExceptionGeneric;
import com.common_lib.utils.exception.InvalidCredentialException;
import com.common_lib.utils.exception.UserAlreadyExists;
import com.common_lib.utils.exception.UserNotFoundException;
import com.common_lib.utils.logger.CustomLogger;
import com.common_lib.utils.security_utils.JwtUtils;
import com.house.dto.LoginRequest;
import com.house.dto.LoginResponse;
import com.house.dto.ProductRequest;
import com.house.dto.RetailerDto;
import com.house.entity.Curtain;
import com.house.entity.Retailer;
import com.house.repository.CurtainRepository;
import com.house.repository.RetailerRepository;
import com.house.utils.UtilsMethods;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RetailerService {

    private final RetailerRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UtilsMethods methods;

    private final CustomLogger logger = CustomLogger.getLogger(RetailerService.class);

    public String register(RetailerDto dto){
        if (repository.existsByRetailerEmail(dto.getRetailerEmail())) throw new UserAlreadyExists("Retailer already exists with this email: "+dto.getRetailerEmail());
        try{
            String generatedId = methods.generateUniqueRetailerId();
            Retailer retailer = Retailer.builder()
                    .retailerEmail(dto.getRetailerEmail())
                    .password(passwordEncoder.encode(dto.getPassword()))
                    .retailerNumber(dto.getRetailerNumber())
                    .retailerAddress(dto.getRetailerAddress())
                    .retailerName(dto.getRetailerName())
                    .products(dto.getProduct())
                    .retailerId(generatedId)
                    .createdAt(LocalDateTime.now())
                    .build();
            repository.save(retailer);
            logger.info("Retailer Registered successfully.");
            return generatedId;
        }
        catch (ExceptionGeneric ge){
            logger.error(ge.getMessage());
            throw new ExceptionGeneric("Something went wrong, not able to register Retailer !!",400);
        }

    }

    public LoginResponse login(LoginRequest request){
        Retailer retailer = repository.findRetailerByRetailerId(request.getEmail());
        if (retailer == null) throw new UserNotFoundException("No retailer is found with this email: "+request.getEmail());
        if(request.getPassword().matches(retailer.getPassword())) throw new InvalidCredentialException("Password is wrong, please enter correct password!!!");
        String token = jwtUtils.generateToken(request.getEmail());
        logger.info("Retailer is logged-in with id: {}",request.getEmail());
        return  LoginResponse.builder()
                .email(request.getEmail())
                .token(token)
                .build();
    }

}
