package com.house.controller;


import com.common_lib.utils.exception.UserAlreadyExists;
import com.common_lib.utils.logger.CustomLogger;
import com.house.dto.LoginRequest;
import com.house.dto.LoginResponse;
import com.house.dto.RegisterRequest;
import com.house.dto.RetailerDto;
import com.house.services.AdminService;
import com.house.services.AuthService;
import com.house.services.RetailerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth APIs", description = "Login & Registration APIs")
public class AuthController {

    private final AuthService authService;
    private final AdminService adminService;
    private final RetailerService retailerService;
    private final CustomLogger log = CustomLogger.getLogger(AuthController.class);

    public AuthController(AuthService authService, AdminService adminService, RetailerService retailerService) {
        this.authService = authService;
        this.adminService = adminService;
        this.retailerService = retailerService;
    }

    @GetMapping("/check")
    public String healthCheck(){
        return "Hi, everything working fine";
    }

    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticate user and return JWT token")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request){
        return  ResponseEntity.status(HttpStatus.OK).body(authService.login(request));
    }


    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        boolean flag = authService.register(request);
        if (flag) {
            log.info("User created successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully.");
        }
        throw new UserAlreadyExists("User is already registered with the email: " + request.getEmail());
    }


    @PostMapping("/admin-login")
    public ResponseEntity<LoginResponse> adminLogin(@RequestBody @Valid LoginRequest request){
        return  ResponseEntity.status(HttpStatus.OK).body(adminService.login(request));
    }


    @PostMapping("/retailer-register")
    public ResponseEntity<?> register(@Valid @RequestBody RetailerDto dto){
        String registered = retailerService.register(dto);
        if (registered != null) return ResponseEntity.ok("Retailer registered successfully.\n Please use this retailer id and your password to login. RetailerID: "+registered);
        return ResponseEntity.status(500).body("Something went wrong!!");
    }

    @PostMapping("/retailer-login")
    public ResponseEntity<?> retailerLogin(@RequestBody LoginRequest request){
        return ResponseEntity.status(HttpStatus.OK).body(retailerService.login(request));

    }


}
