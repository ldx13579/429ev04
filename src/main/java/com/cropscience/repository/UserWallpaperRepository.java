package com.cropscience.repository;

import com.cropscience.entity.UserWallpaper;
import com.cropscience.entity.Wallpaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserWallpaperRepository extends JpaRepository<UserWallpaper, Long> {
    
    List<UserWallpaper> findByUserIdOrderByUnlockedAtDesc(String userId);
    
    boolean existsByUserIdAndWallpaper(String userId, Wallpaper wallpaper);
    
    boolean existsByUserIdAndWallpaperId(String userId, Long wallpaperId);
    
    long countByUserId(String userId);
}
