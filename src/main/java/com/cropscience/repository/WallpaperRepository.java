package com.cropscience.repository;

import com.cropscience.entity.Wallpaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WallpaperRepository extends JpaRepository<Wallpaper, Long> {
    
    Optional<Wallpaper> findByCode(String code);
    
    List<Wallpaper> findByIsActiveTrueOrderBySortOrderAsc();
    
    List<Wallpaper> findByIsActiveTrueAndCategoryOrderBySortOrderAsc(Wallpaper.WallpaperCategory category);
    
    @Query("SELECT w FROM Wallpaper w WHERE w.isActive = true AND " +
           "(w.requiredScore IS NULL OR w.requiredScore <= :score) " +
           "ORDER BY w.sortOrder ASC")
    List<Wallpaper> findUnlockedWallpapers(@Param("score") int score);
    
    @Query("SELECT w FROM Wallpaper w WHERE w.isActive = true AND w.requiredScore > :score ORDER BY w.sortOrder ASC")
    List<Wallpaper> findLockedWallpapers(@Param("score") int score);
}
