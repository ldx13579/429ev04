package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CropRepository extends JpaRepository<Crop, Long> {
    List<Crop> findByCategory(CropCategory category);
    
    List<Crop> findByCategoryOrderByViewCountDesc(CropCategory category);
    
    Optional<Crop> findByName(String name);
    
    @Query("SELECT c FROM Crop c WHERE c.name LIKE %:keyword% OR c.pinyin LIKE %:keyword% OR c.pinyinFirstLetter LIKE %:keyword% OR c.pinyinVariants LIKE %:keyword%")
    List<Crop> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Crop c WHERE c.name LIKE %:keyword% OR c.pinyin LIKE %:keyword% OR c.pinyinFirstLetter LIKE %:keyword% OR c.pinyinVariants LIKE %:keyword% OR c.family LIKE %:keyword% OR c.genus LIKE %:keyword% OR c.uses LIKE %:keyword%")
    List<Crop> searchByAdvancedKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Crop c WHERE c.suitableSeasons LIKE %:season%")
    List<Crop> findBySeason(@Param("season") String season);
    
    List<Crop> findTop10ByOrderByViewCountDesc();
    
    List<Crop> findTop10ByOrderByFavoriteCountDesc();
    
    @Query("SELECT c FROM Crop c WHERE c.name LIKE %:name%")
    List<Crop> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT c FROM Crop c WHERE c.family LIKE %:family%")
    List<Crop> findByFamilyContaining(@Param("family") String family);
    
    @Query("SELECT c FROM Crop c WHERE c.uses LIKE %:use%")
    List<Crop> findByUsesContaining(@Param("use") String use);
    
    @Modifying
    @Query("UPDATE Crop c SET c.viewCount = c.viewCount + 1 WHERE c.id = :id")
    int incrementViewCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Crop c SET c.favoriteCount = c.favoriteCount + 1 WHERE c.id = :id")
    int incrementFavoriteCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Crop c SET c.favoriteCount = CASE WHEN c.favoriteCount > 0 THEN c.favoriteCount - 1 ELSE 0 END WHERE c.id = :id")
    int decrementFavoriteCount(@Param("id") Long id);
    
    @Query("SELECT COUNT(d) > 0 FROM Disease d WHERE d.crop.id = :cropId")
    boolean hasRelatedDiseases(@Param("cropId") Long cropId);
    
    @Query("SELECT COUNT(p) > 0 FROM Pest p WHERE p.crop.id = :cropId")
    boolean hasRelatedPests(@Param("cropId") Long cropId);
    
    default boolean hasRelations(Long cropId) {
        return hasRelatedDiseases(cropId) || hasRelatedPests(cropId);
    }
}
