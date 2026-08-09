package com.house.repository;

import com.house.entity.Retailer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RetailerRepository extends JpaRepository<Retailer,Long> {
    Boolean existsByRetailerEmail(String email);
    Retailer findRetailerByRetailerId(String retailerId);
    boolean existsByRetailerId(String id);
}
