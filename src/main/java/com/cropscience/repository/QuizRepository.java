package com.cropscience.repository;

import com.cropscience.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    
    List<Quiz> findByIsActiveTrue();
    
    List<Quiz> findByIsActiveTrueAndType(Quiz.QuizType type);
    
    List<Quiz> findByIsActiveTrueAndDifficulty(Quiz.QuizDifficulty difficulty);
    
    @Query("SELECT q FROM Quiz q WHERE q.isActive = true ORDER BY RAND() LIMIT :count")
    List<Quiz> findRandomActiveQuizzes(@Param("count") int count);
    
    @Query("SELECT q FROM Quiz q WHERE q.isActive = true AND q.difficulty = :difficulty ORDER BY RAND() LIMIT :count")
    List<Quiz> findRandomActiveQuizzesByDifficulty(@Param("difficulty") Quiz.QuizDifficulty difficulty, @Param("count") int count);
    
    @Query("SELECT q FROM Quiz q WHERE q.isActive = true AND q.type = :type ORDER BY RAND() LIMIT :count")
    List<Quiz> findRandomActiveQuizzesByType(@Param("type") Quiz.QuizType type, @Param("count") int count);
    
    @Query(value = "SELECT * FROM quizzes WHERE is_active = true ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Optional<Quiz> findRandomActiveQuiz();
    
    @Query(value = "SELECT * FROM quizzes WHERE is_active = true AND difficulty = :difficulty ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Optional<Quiz> findRandomActiveQuizByDifficulty(@Param("difficulty") String difficulty);
    
    long countByIsActiveTrue();
    
    long countByIsActiveTrueAndDifficulty(Quiz.QuizDifficulty difficulty);
}
