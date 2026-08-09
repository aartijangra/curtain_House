package com.house.repository;

import com.house.entity.Curtain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CurtainRepository extends JpaRepository<Curtain, Long> {

    List<Curtain> findByNameContainingIgnoreCase(String name);

    List<Curtain> findByColorIgnoreCase(String color);

    List<Curtain> findByMaterialIgnoreCase(String material);

    List<Curtain> findByPriceBetween(BigDecimal min, BigDecimal max);

    List<Curtain> findByRetailerId(Long retailerId);

    @Query(""" 
    SELECT c FROM Curtain c
    WHERE (:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')))
    AND (:color IS NULL OR LOWER(c.color) = LOWER(:color))
    AND (:material IS NULL OR LOWER(c.material) = LOWER(:material))
    AND (:minPrice IS NULL OR c.price >= :minPrice)
    AND (:maxPrice IS NULL OR c.price <= :maxPrice)
""")
    List<Curtain> searchCurtains(
            String name,
            String color,
            String material,
            BigDecimal minPrice,
            BigDecimal maxPrice
    );

}
