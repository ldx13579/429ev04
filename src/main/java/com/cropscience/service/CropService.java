package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropCategory;
import com.cropscience.repository.CropRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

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
        String pinyinKeyword = pinyinService.getPinyin(keyword);
        String firstLetter = pinyinService.getFirstLetter(keyword);
        
        List<Crop> results = cropRepository.searchByKeyword(keyword);
        if (results.isEmpty()) {
            results = cropRepository.searchByKeyword(pinyinKeyword);
        }
        if (results.isEmpty()) {
            results = cropRepository.searchByKeyword(firstLetter);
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
        crop.setPinyin(pinyinService.getPinyin(crop.getName()));
        crop.setPinyinFirstLetter(pinyinService.getFirstLetter(crop.getName()));
        return cropRepository.save(crop);
    }
    
    @Transactional
    public void incrementViewCount(Long cropId) {
        cropRepository.findById(cropId).ifPresent(crop -> {
            crop.setViewCount(crop.getViewCount() + 1);
            cropRepository.save(crop);
        });
    }
    
    @Transactional
    public void incrementFavoriteCount(Long cropId) {
        cropRepository.findById(cropId).ifPresent(crop -> {
            crop.setFavoriteCount(crop.getFavoriteCount() + 1);
            cropRepository.save(crop);
        });
    }
    
    @Transactional
    public void decrementFavoriteCount(Long cropId) {
        cropRepository.findById(cropId).ifPresent(crop -> {
            if (crop.getFavoriteCount() > 0) {
                crop.setFavoriteCount(crop.getFavoriteCount() - 1);
                cropRepository.save(crop);
            }
        });
    }
    
    @Transactional
    public void deleteCrop(Long id) {
        cropRepository.deleteById(id);
    }
}
