package com.cropscience.repository;

import com.cropscience.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    Optional<SearchHistory> findByKeywordAndUserId(String keyword, String userId);
    
    Optional<SearchHistory> findByKeyword(String keyword);
    
    List<SearchHistory> findTop10ByOrderBySearchCountDesc();
    
    @Query("SELECT s FROM SearchHistory s WHERE s.lastSearchedAt >= :startTime ORDER BY s.searchCount DESC")
    List<SearchHistory> findRecentPopularSearches(@Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT s FROM SearchHistory s WHERE s.userId = :userId ORDER BY s.lastSearchedAt DESC")
    List<SearchHistory> findByUserIdOrderByLastSearchedAtDesc(@Param("userId") String userId);
}
