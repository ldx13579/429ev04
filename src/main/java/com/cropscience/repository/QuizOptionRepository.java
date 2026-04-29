package com.cropscience.repository;

import com.cropscience.entity.Quiz;
import com.cropscience.entity.QuizOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizOptionRepository extends JpaRepository<QuizOption, Long> {
    
    List<QuizOption> findByQuizOrderBySortOrderAsc(Quiz quiz);
    
    List<QuizOption> findByQuizIdOrderBySortOrderAsc(Long quizId);
    
    Optional<QuizOption> findByQuizAndSortOrder(Quiz quiz, Integer sortOrder);
    
    void deleteByQuiz(Quiz quiz);
    
    void deleteByQuizId(Long quizId);
    
    long countByQuiz(Quiz quiz);
    
    long countByQuizId(Long quizId);
}
