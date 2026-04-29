package com.cropscience.repository;

import com.cropscience.entity.Answer;
import com.cropscience.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    
    List<Answer> findByQuestionOrderByIsAcceptedDescLikeCountDescCreatedAtAsc(Question question);
    
    List<Answer> findByUserIdOrderByCreatedAtDesc(String userId);
    
    List<Answer> findByIsAcceptedTrueAndQuestion(Question question);
    
    @Query("SELECT a FROM Answer a WHERE a.question.id = :questionId ORDER BY a.isAccepted DESC, a.likeCount DESC, a.createdAt ASC")
    List<Answer> findByQuestionIdOrdered(@Param("questionId") Long questionId);
    
    @Modifying
    @Query("UPDATE Answer a SET a.likeCount = a.likeCount + 1 WHERE a.id = :id")
    int incrementLikeCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Answer a SET a.likeCount = CASE WHEN a.likeCount > 0 THEN a.likeCount - 1 ELSE 0 END WHERE a.id = :id")
    int decrementLikeCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Answer a SET a.isAccepted = true, a.acceptedAt = CURRENT_TIMESTAMP WHERE a.id = :id")
    int markAsAccepted(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Answer a SET a.isAccepted = false WHERE a.id = :id")
    int unmarkAsAccepted(@Param("id") Long id);
}
