package com.house.services;

import com.common_lib.utils.exception.UserNotFoundException;
import com.house.dto.CurtainDto;
import com.house.dto.ProductRequest;
import com.house.entity.Curtain;
import com.house.entity.Retailer;
import com.house.repository.CurtainRepository;
import com.house.repository.RetailerRepository;
import com.house.utils.UtilsMethods;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final CurtainRepository curtainRepository;
    private final RetailerRepository repository;

    @Transactional
    public boolean addProduct(ProductRequest dto){
        if (dto != null){
            Retailer retailerByRetailerId = repository.findRetailerByRetailerId(dto.getRetailerId());
            if (retailerByRetailerId == null) throw new UserNotFoundException("No retailer found with this id: "+dto.getRetailerId());
            Curtain curtain = Curtain.builder()
                    .curtainCode(UUID.randomUUID().toString())
                    .name(dto.getName())
                    .description(dto.getDescription())
                    .size(dto.getSize())
                    .price(dto.getPrice())
                    .material(dto.getMaterial())
                    .stockQuantity(dto.getStockQuantity())
                    .imageUrl(dto.getImageUrl())
                    .color(dto.getColor())
                    .retailer(retailerByRetailerId)
                    .build();
            curtainRepository.save(curtain);
            return true;
        }
        return false;
    }

    public List<CurtainDto> getAllCurtains(){
        List<Curtain> curtainList = curtainRepository.findAll();
        return curtainList.stream()
                .map(curtain -> {
                    return CurtainDto.builder()
                            .name(curtain.getName())
                            .curtainCode(curtain.getCurtainCode())
                            .color(curtain.getColor())
                            .price(curtain.getPrice())
                            .description(curtain.getDescription())
                            .material(curtain.getMaterial())
                            .imageUrl(curtain.getImageUrl())
                            .size(curtain.getSize())
                            .retailerName(curtain.getRetailer().getRetailerName())
                            .build();
                })
                .toList();
    }
}
