package com.cropscience.controller;

import com.cropscience.entity.Crop;
import com.cropscience.entity.UserFavorite;
import com.cropscience.service.CropService;
import com.cropscience.service.UserFavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {
    
    private final UserFavoriteService favoriteService;
    private final CropService cropService;
    
    @PostMapping("/toggle")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleFavorite(
            @RequestParam Long cropId,
            @RequestParam(defaultValue = "CROP") String type,
            @RequestParam(required = false) Long targetId,
            @RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Crop crop = cropService.getCropById(cropId)
                    .orElseThrow(() -> new IllegalArgumentException("作物不存在"));
            
            UserFavorite.FavoriteType favoriteType = UserFavorite.FavoriteType.valueOf(type.toUpperCase());
            Long actualTargetId = targetId != null ? targetId : cropId;
            
            boolean wasFavorite = favoriteService.isFavorite(userId, crop, favoriteType, actualTargetId);
            favoriteService.toggleFavorite(userId, crop, favoriteType, actualTargetId);
            boolean isFavorite = favoriteService.isFavorite(userId, crop, favoriteType, actualTargetId);
            
            result.put("success", true);
            result.put("isFavorite", isFavorite);
            result.put("action", wasFavorite ? "removed" : "added");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
    
    @GetMapping("/check")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkFavorite(
            @RequestParam Long cropId,
            @RequestParam(defaultValue = "CROP") String type,
            @RequestParam(required = false) Long targetId,
            @RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            Crop crop = cropService.getCropById(cropId)
                    .orElseThrow(() -> new IllegalArgumentException("作物不存在"));
            
            UserFavorite.FavoriteType favoriteType = UserFavorite.FavoriteType.valueOf(type.toUpperCase());
            Long actualTargetId = targetId != null ? targetId : cropId;
            
            boolean isFavorite = favoriteService.isFavorite(userId, crop, favoriteType, actualTargetId);
            
            result.put("success", true);
            result.put("isFavorite", isFavorite);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
