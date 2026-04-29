package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.Disease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiseaseRepository extends JpaRepository<Disease, Long> {
    List<Disease> findByCrop(Crop crop);
    
    List<Disease> findByCropOrderBySeverityLevelDesc(Crop crop);
    
    List<Disease> findByNameContaining(String name);
}
