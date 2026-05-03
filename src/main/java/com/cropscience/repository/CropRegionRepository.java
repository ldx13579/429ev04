package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropRegion;
import com.cropscience.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CropRegionRepository extends JpaRepository<CropRegion, Long> {
    
    List<CropRegion> findByRegionOrderBySortOrderAsc(Region region);
    
    List<CropRegion> findByRegionIdOrderBySortOrderAsc(Long regionId);
    
    List<CropRegion> findByCropOrderBySortOrderAsc(Crop crop);
    
    List<CropRegion> findByRegionAndSuitabilityOrderBySortOrderAsc(Region region, CropRegion.SuitabilityLevel suitability);
    
    @Query("SELECT cr FROM CropRegion cr WHERE cr.region.id = :regionId ORDER BY " +
           "CASE cr.suitability " +
           "WHEN 'HIGHLY_RECOMMENDED' THEN 1 " +
           "WHEN 'RECOMMENDED' THEN 2 " +
           "WHEN 'SUITABLE' THEN 3 " +
           "WHEN 'NOT_RECOMMENDED' THEN 4 END, " +
           "cr.sortOrder ASC")
    List<CropRegion> findByRegionIdOrderedBySuitability(@Param("regionId") Long regionId);
    
    @Query("SELECT cr FROM CropRegion cr WHERE cr.region.id = :regionId " +
           "AND cr.suitability != 'NOT_RECOMMENDED' ORDER BY " +
           "CASE cr.suitability " +
           "WHEN 'HIGHLY_RECOMMENDED' THEN 1 " +
           "WHEN 'RECOMMENDED' THEN 2 " +
           "WHEN 'SUITABLE' THEN 3 END, " +
           "cr.sortOrder ASC")
    List<CropRegion> findSuitableCropsByRegionId(@Param("regionId") Long regionId);
}
