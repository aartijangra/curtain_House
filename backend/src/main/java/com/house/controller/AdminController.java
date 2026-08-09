package com.house.controller;

import com.common_lib.utils.exception.ExceptionGeneric;
import com.house.dto.RetailerDto;
import com.house.dto.UserDto;
import com.house.services.AdminService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Admin APIs", description = "Admin operations")
@RequestMapping("/admin")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {this.service = service;}

    @GetMapping("/get-Users")
    public ResponseEntity<List<UserDto>> getAllUser(){
        List<UserDto> users = service.allUsers();
        if (CollectionUtils.isEmpty(users)){
            throw new ExceptionGeneric("No Users are there, list is empty",HttpStatus.NO_CONTENT.value());
        }
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id){
        boolean flag = service.deleteUser(id);
        if (flag) return ResponseEntity.ok("User deleted successfully with id: "+id);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
    }

    @DeleteMapping("/delete-retailer/{id}")
    public ResponseEntity<String> deleteRetailer(@PathVariable String id){
        boolean flag = service.deleteRetailer(id);
        if (flag) return ResponseEntity.ok("Retailer deleted successfully with id: "+id);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
    }

    @GetMapping("/get-retailer")
    public ResponseEntity<List<RetailerDto>> getAllRetailer(){
        List<RetailerDto> allRetailer = service.allRetailer();
        if (CollectionUtils.isEmpty(allRetailer)) throw new ExceptionGeneric("No retailers found!!",HttpStatus.NO_CONTENT.value());
        return ResponseEntity.ok(allRetailer);
    }
}
