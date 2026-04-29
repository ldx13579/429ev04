package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.Pest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PestRepository extends JpaRepository<Pest, Long> {
    List<Pest> findByCrop(Crop crop);
    
    List<Pest> findByCropOrderBySeverityLevelDesc(Crop crop);
    
    List<Pest> findByNameContaining(String name);
}
