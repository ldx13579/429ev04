package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.UserFavorite;
import com.cropscience.repository.UserFavoriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserFavoriteService {
    
    private final UserFavoriteRepository favoriteRepository;
    private final CropService cropService;
    
    public List<UserFavorite> getUserFavorites(String userId) {
        return favoriteRepository.findByUserId(userId);
    }
    
    public List<UserFavorite> getUserFavoritesByType(String userId, UserFavorite.FavoriteType type) {
        return favoriteRepository.findByUserIdAndType(userId, type);
    }
    
    public boolean isFavorite(String userId, Crop crop, UserFavorite.FavoriteType type, Long targetId) {
        return favoriteRepository.existsByUserIdAndCropAndTypeAndTargetId(userId, crop, type, targetId);
    }
    
    @Transactional
    public void addFavorite(String userId, Crop crop, UserFavorite.FavoriteType type, Long targetId) {
        if (favoriteRepository.existsByUserIdAndCropAndTypeAndTargetId(userId, crop, type, targetId)) {
            return;
        }
        
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setCrop(crop);
        favorite.setType(type);
        favorite.setTargetId(targetId);
        
        favoriteRepository.save(favorite);
        
        if (type == UserFavorite.FavoriteType.CROP) {
            cropService.incrementFavoriteCount(crop.getId());
        }
    }
    
    @Transactional
    public void removeFavorite(String userId, Crop crop, UserFavorite.FavoriteType type, Long targetId) {
        if (!favoriteRepository.existsByUserIdAndCropAndTypeAndTargetId(userId, crop, type, targetId)) {
            return;
        }
        
        favoriteRepository.deleteByUserIdAndCropAndTypeAndTargetId(userId, crop, type, targetId);
        
        if (type == UserFavorite.FavoriteType.CROP) {
            cropService.decrementFavoriteCount(crop.getId());
        }
    }
    
    @Transactional
    public void toggleFavorite(String userId, Crop crop, UserFavorite.FavoriteType type, Long targetId) {
        if (isFavorite(userId, crop, type, targetId)) {
            removeFavorite(userId, crop, type, targetId);
        } else {
            addFavorite(userId, crop, type, targetId);
        }
    }
}
