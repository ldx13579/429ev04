package com.cropscience.repository;

import com.cropscience.entity.Question;
import com.cropscience.entity.QuestionLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuestionLikeRepository extends JpaRepository<QuestionLike, Long> {
    
    Optional<QuestionLike> findByUserIdAndQuestion(String userId, Question question);
    
    boolean existsByUserIdAndQuestion(String userId, Question question);
    
    boolean existsByUserIdAndQuestionId(String userId, Long questionId);
    
    void deleteByUserIdAndQuestion(String userId, Question question);
}
