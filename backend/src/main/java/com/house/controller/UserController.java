package com.house.controller;

import com.common_lib.utils.exception.ExceptionGeneric;
import com.common_lib.utils.logger.CustomLogger;
import com.house.dto.ProfileDto;
import com.house.dto.UserDto;
import com.house.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "User APIs", description = "User related APIs")
@RequestMapping("/users-api")
public class UserController {

    private final UserService userService;

    CustomLogger logger = CustomLogger.getLogger(UserController.class);

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody UserDto userDto){
        logger.info("User email is: {}",getEmailOfUser());
        boolean updatedUser = userService.updateUser(userDto, getEmailOfUser());
        if (updatedUser){
            return ResponseEntity.ok("User updated Successfully");
        }
        throw new ExceptionGeneric("User not updated, Something went wrong !!!",500);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(){
        ProfileDto userByEmail = userService.getUserByEmail(getEmailOfUser());
        if (userByEmail != null){
            logger.info("Profile: {}",userByEmail.toString());
            return ResponseEntity.status(200).body(userByEmail);
        }
        throw new ExceptionGeneric("Something went wrong!!",500);
    }

    public String getEmailOfUser(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
}
