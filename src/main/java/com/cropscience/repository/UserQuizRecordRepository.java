package com.cropscience.repository;

import com.cropscience.entity.UserQuizRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserQuizRecordRepository extends JpaRepository<UserQuizRecord, Long> {
    
    List<UserQuizRecord> findByUserIdOrderByCreatedAtDesc(String userId);
    
    List<UserQuizRecord> findByUserIdAndIsTrueOrderByCreatedAtDesc(String userId);
    
    List<UserQuizRecord> findByQuizId(Long quizId);
    
    boolean existsByUserIdAndQuizId(String userId, Long quizId);
    
    Optional<UserQuizRecord> findFirstByUserIdOrderByCreatedAtDesc(String userId);
    
    @Query("SELECT COUNT(r) FROM UserQuizRecord r WHERE r.userId = :userId AND r.isCorrect = true")
    long countCorrectByUserId(@Param("userId") String userId);
    
    @Query("SELECT COUNT(r) FROM UserQuizRecord r WHERE r.userId = :userId")
    long countByUserId(@Param("userId") String userId);
}
