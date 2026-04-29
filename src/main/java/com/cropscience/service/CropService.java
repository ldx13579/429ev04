package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropCategory;
import com.cropscience.repository.CropRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CropService {
    
    private final CropRepository cropRepository;
    private final PinyinService pinyinService;
    
    public List<Crop> getAllCrops() {
        return cropRepository.findAll();
    }
    
    public Optional<Crop> getCropById(Long id) {
        return cropRepository.findById(id);
    }
    
    public Optional<Crop> getCropByName(String name) {
        return cropRepository.findByName(name);
    }
    
    public List<Crop> getCropsByCategory(CropCategory category) {
        return cropRepository.findByCategoryOrderByViewCountDesc(category);
    }
    
    public List<Crop> searchCrops(String keyword) {
        List<Crop> results = cropRepository.searchByKeyword(keyword);
        
        if (results.isEmpty()) {
            String pinyinKeyword = pinyinService.getPinyin(keyword);
            if (!pinyinKeyword.equals(keyword)) {
                results = cropRepository.searchByKeyword(pinyinKeyword);
            }
        }
        
        if (results.isEmpty()) {
            String firstLetter = pinyinService.getFirstLetter(keyword);
            if (!firstLetter.equals(keyword) && !firstLetter.isEmpty()) {
                results = cropRepository.searchByKeyword(firstLetter);
            }
        }
        
        return results;
    }
    
    public List<Crop> searchCropsAdvanced(String keyword) {
        return cropRepository.searchByAdvancedKeyword(keyword);
    }
    
    public List<Crop> getCropsBySeason(String season) {
        return cropRepository.findBySeason(season);
    }
    
    public List<Crop> getTopViewedCrops() {
        return cropRepository.findTop10ByOrderByViewCountDesc();
    }
    
    public List<Crop> getTopFavoriteCrops() {
        return cropRepository.findTop10ByOrderByFavoriteCountDesc();
    }
    
    @Transactional
    public Crop saveCrop(Crop crop) {
        crop.setPinyin(pinyinService.getPrimaryPinyin(crop.getName()));
        crop.setPinyinFirstLetter(pinyinService.getPrimaryFirstLetter(crop.getName()));
        
        Set<String> allVariants = pinyinService.getAllSearchKeywords(crop.getName());
        if (!allVariants.isEmpty()) {
            StringJoiner sj = new StringJoiner(",");
            for (String variant : allVariants) {
                sj.add(variant);
            }
            crop.setPinyinVariants(sj.toString());
        }
        
        return cropRepository.save(crop);
    }
    
    @Transactional
    public void incrementViewCount(Long cropId) {
        cropRepository.incrementViewCount(cropId);
    }
    
    @Transactional
    public void incrementFavoriteCount(Long cropId) {
        cropRepository.incrementFavoriteCount(cropId);
    }
    
    @Transactional
    public void decrementFavoriteCount(Long cropId) {
        cropRepository.decrementFavoriteCount(cropId);
    }
    
    public boolean hasRelations(Long cropId) {
        return cropRepository.hasRelations(cropId);
    }
    
    @Transactional
    public void deleteCrop(Long id) {
        if (hasRelations(id)) {
            throw new IllegalStateException("无法删除作物(ID: " + id + ")，存在关联的病虫害数据，请先删除关联数据。");
        }
        cropRepository.deleteById(id);
    }
}
