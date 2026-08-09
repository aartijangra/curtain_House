package com.house.controller;

import com.common_lib.utils.exception.ExceptionGeneric;
import com.common_lib.utils.exception.ProductNotFound;
import com.common_lib.utils.logger.CustomLogger;
import com.house.dto.CurtainDto;
import com.house.dto.LoginRequest;
import com.house.dto.ProductRequest;
import com.house.dto.RetailerDto;
import com.house.services.ProductService;
import com.house.services.RetailerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product-api")
@Tag(name = "Product APIs", description = "Product management APIs")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final static CustomLogger logger = CustomLogger.getLogger(ProductController.class);

    @PostMapping("/add-curtain")
    public ResponseEntity<?> addCurtain(@RequestBody @Valid ProductRequest request){
        boolean productAdded = productService.addProduct(request);
        if (productAdded) return ResponseEntity.ok("Curtain is added in the list");
        throw new ExceptionGeneric("Something went wrong while adding the curtain!!",500);
    }
    @GetMapping("/get-allCurtain")
    public ResponseEntity<?> fetchAllCurtain(){
        List<CurtainDto> allCurtains = productService.getAllCurtains();
        if (allCurtains != null) return ResponseEntity.ok(allCurtains);
        throw new ProductNotFound("There is no curtains to show!!!");
    }
}
