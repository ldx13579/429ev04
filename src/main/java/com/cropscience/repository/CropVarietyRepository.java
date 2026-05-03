package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropVariety;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CropVarietyRepository extends JpaRepository<CropVariety, Long> {
    
    List<CropVariety> findByCropOrderBySortOrderAsc(Crop crop);
    
    List<CropVariety> findByCropIdOrderBySortOrderAsc(Long cropId);
    
    Optional<CropVariety> findByCropAndVarietyName(Crop crop, String varietyName);
    
    Optional<CropVariety> findByCropIdAndVarietyName(Long cropId, String varietyName);
    
    List<CropVariety> findByCropAndIsRecommendedTrueOrderBySortOrderAsc(Crop crop);
    
    List<CropVariety> findByCropIdAndIsRecommendedTrueOrderBySortOrderAsc(Long cropId);
    
    List<CropVariety> findByVarietyTypeOrderBySortOrderAsc(String varietyType);
    
    long countByCrop(Crop crop);
    
    long countByCropId(Long cropId);
}
