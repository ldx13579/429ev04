package com.cropscience.repository;

import com.cropscience.entity.Badge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BadgeRepository extends JpaRepository<Badge, Long> {
    
    Optional<Badge> findByCode(String code);
    
    List<Badge> findByIsActiveTrueOrderBySortOrderAsc();
    
    List<Badge> findByIsActiveTrueAndRarityOrderBySortOrderAsc(Badge.BadgeRarity rarity);
    
    @Query("SELECT b FROM Badge b WHERE b.isActive = true AND " +
           "(b.requiredScore IS NULL OR b.requiredScore <= :score) AND " +
           "(b.requiredQuizzes IS NULL OR b.requiredQuizzes <= :quizzes) AND " +
           "(b.requiredCorrectStreak IS NULL OR b.requiredCorrectStreak <= :streak) " +
           "ORDER BY b.sortOrder ASC")
    List<Badge> findEligibleBadges(@Param("score") int score, @Param("quizzes") int quizzes, @Param("streak") int streak);
}
