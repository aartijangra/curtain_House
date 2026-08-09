package com.house.utils;

import com.house.repository.CurtainRepository;
import com.house.repository.RetailerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UtilsMethods {

    private final RetailerRepository repository;
    private final CurtainRepository curtainRepository;

    public String generateUniqueRetailerId() {
        String id;
        do {
            int number = (int)(Math.random() * 9000) + 1000;
            id = "Rid_" + number;
        } while (repository.existsByRetailerId(id));
        return id;
    }

}
