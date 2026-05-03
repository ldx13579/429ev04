package com.cropscience.repository;

import com.cropscience.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {
    
    List<Region> findByTypeOrderBySortOrderAsc(Region.RegionType type);
    
    List<Region> findByParentOrderBySortOrderAsc(Region parent);
    
    List<Region> findByParentIdOrderBySortOrderAsc(Long parentId);
    
    Optional<Region> findByCode(String code);
    
    Optional<Region> findByNameAndType(String name, Region.RegionType type);
    
    List<Region> findByClimateZoneOrderBySortOrderAsc(String climateZone);
}
