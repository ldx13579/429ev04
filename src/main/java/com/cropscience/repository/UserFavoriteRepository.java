package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {
    List<UserFavorite> findByUserId(String userId);
    
    List<UserFavorite> findByUserIdAndType(String userId, UserFavorite.FavoriteType type);
    
    Optional<UserFavorite> findByUserIdAndCropAndTypeAndTargetId(String userId, Crop crop, UserFavorite.FavoriteType type, Long targetId);
    
    boolean existsByUserIdAndCropAndTypeAndTargetId(String userId, Crop crop, UserFavorite.FavoriteType type, Long targetId);
    
    void deleteByUserIdAndCropAndTypeAndTargetId(String userId, Crop crop, UserFavorite.FavoriteType type, Long targetId);
}
