package com.cropscience.repository;

import com.cropscience.entity.UserScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserScoreRepository extends JpaRepository<UserScore, Long> {
    
    Optional<UserScore> findByUserId(String userId);
    
    boolean existsByUserId(String userId);
    
    @Modifying
    @Query("UPDATE UserScore us SET us.currentScore = us.currentScore + :points, us.totalScore = us.totalScore + :points WHERE us.userId = :userId")
    int addPoints(@Param("userId") String userId, @Param("points") int points);
    
    @Modifying
    @Query("UPDATE UserScore us SET us.quizzesCompleted = us.quizzesCompleted + 1 WHERE us.userId = :userId")
    int incrementQuizzesCompleted(@Param("userId") String userId);
    
    @Modifying
    @Query("UPDATE UserScore us SET us.correctAnswers = us.correctAnswers + 1, us.consecutiveCorrect = us.consecutiveCorrect + 1 WHERE us.userId = :userId")
    int incrementCorrectAnswers(@Param("userId") String userId);
    
    @Modifying
    @Query("UPDATE UserScore us SET us.incorrectAnswers = us.incorrectAnswers + 1, us.consecutiveCorrect = 0 WHERE us.userId = :userId")
    int incrementIncorrectAnswers(@Param("userId") String userId);
    
    @Modifying
    @Query("UPDATE UserScore us SET us.maxConsecutiveCorrect = :maxConsecutive WHERE us.userId = :userId AND us.maxConsecutiveCorrect < :maxConsecutive")
    int updateMaxConsecutiveCorrect(@Param("userId") String userId, @Param("maxConsecutive") int maxConsecutive);
    
    @Query("SELECT us.consecutiveCorrect FROM UserScore us WHERE us.userId = :userId")
    Optional<Integer> findConsecutiveCorrectByUserId(@Param("userId") String userId);
    
    @Query("SELECT us.currentScore FROM UserScore us WHERE us.userId = :userId")
    Optional<Integer> findCurrentScoreByUserId(@Param("userId") String userId);
}
