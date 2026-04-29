package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropCategory;
import org.springframework.data.jpa.repository.JpaRepository;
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
    
    @Query("SELECT c FROM Crop c WHERE c.name LIKE %:keyword% OR c.pinyin LIKE %:keyword% OR c.pinyinFirstLetter LIKE %:keyword%")
    List<Crop> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Crop c WHERE c.name LIKE %:keyword% OR c.pinyin LIKE %:keyword% OR c.pinyinFirstLetter LIKE %:keyword% OR c.family LIKE %:keyword% OR c.genus LIKE %:keyword% OR c.uses LIKE %:keyword%")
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
}
