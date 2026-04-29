package com.cropscience.repository;

import com.cropscience.entity.Answer;
import com.cropscience.entity.AnswerLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnswerLikeRepository extends JpaRepository<AnswerLike, Long> {
    
    Optional<AnswerLike> findByUserIdAndAnswer(String userId, Answer answer);
    
    boolean existsByUserIdAndAnswer(String userId, Answer answer);
    
    boolean existsByUserIdAndAnswerId(String userId, Long answerId);
    
    void deleteByUserIdAndAnswer(String userId, Answer answer);
}
