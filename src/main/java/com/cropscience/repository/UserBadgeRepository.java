package com.cropscience.repository;

import com.cropscience.entity.Badge;
import com.cropscience.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    
    List<UserBadge> findByUserIdOrderByEarnedAtDesc(String userId);
    
    boolean existsByUserIdAndBadge(String userId, Badge badge);
    
    boolean existsByUserIdAndBadgeId(String userId, Long badgeId);
    
    long countByUserId(String userId);
}
