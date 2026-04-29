package com.cropscience.service;

import com.cropscience.entity.CropRegion;
import com.cropscience.entity.Region;
import com.cropscience.repository.CropRegionRepository;
import com.cropscience.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegionService {
    
    private final RegionRepository regionRepository;
    private final CropRegionRepository cropRegionRepository;
    
    public List<Region> getAllProvinces() {
        return regionRepository.findByTypeOrderBySortOrderAsc(Region.RegionType.PROVINCE);
    }
    
    public List<Region> getAllClimateZones() {
        return regionRepository.findByTypeOrderBySortOrderAsc(Region.RegionType.CLIMATE_ZONE);
    }
    
    public List<Region> getChildrenByParentId(Long parentId) {
        return regionRepository.findByParentIdOrderBySortOrderAsc(parentId);
    }
    
    public Optional<Region> getRegionById(Long id) {
        return regionRepository.findById(id);
    }
    
    public Optional<Region> getRegionByCode(String code) {
        return regionRepository.findByCode(code);
    }
    
    public List<CropRegion> getSuitableCropsByRegion(Long regionId) {
        return cropRegionRepository.findSuitableCropsByRegionId(regionId);
    }
    
    public List<CropRegion> getAllCropsByRegionOrdered(Long regionId) {
        return cropRegionRepository.findByRegionIdOrderedBySuitability(regionId);
    }
    
    public String getSuitabilityText(CropRegion.SuitabilityLevel level) {
        return switch (level) {
            case HIGHLY_RECOMMENDED -> "高度推荐";
            case RECOMMENDED -> "推荐";
            case SUITABLE -> "适宜";
            case NOT_RECOMMENDED -> "不推荐";
        };
    }
    
    public String getSuitabilityColor(CropRegion.SuitabilityLevel level) {
        return switch (level) {
            case HIGHLY_RECOMMENDED -> "#2e7d32";
            case RECOMMENDED -> "#558b2f";
            case SUITABLE -> "#689f38";
            case NOT_RECOMMENDED -> "#e53935";
        };
    }
}
