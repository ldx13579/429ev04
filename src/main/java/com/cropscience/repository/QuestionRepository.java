package com.cropscience.repository;

import com.cropscience.entity.Crop;
import com.cropscience.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    List<Question> findByIsResolvedOrderByCreatedAtDesc(Boolean isResolved);
    
    List<Question> findByTypeOrderByCreatedAtDesc(Question.QuestionType type);
    
    List<Question> findByRelatedCropOrderByCreatedAtDesc(Crop crop);
    
    List<Question> findByUserIdOrderByCreatedAtDesc(String userId);
    
    List<Question> findTop10ByOrderByViewCountDesc();
    
    List<Question> findTop10ByOrderByLikeCountDesc();
    
    List<Question> findTop10ByOrderByAnswerCountDesc();
    
    @Query("SELECT q FROM Question q WHERE q.title LIKE %:keyword% OR q.content LIKE %:keyword% ORDER BY q.createdAt DESC")
    List<Question> searchByKeyword(@Param("keyword") String keyword);
    
    @Modifying
    @Query("UPDATE Question q SET q.viewCount = q.viewCount + 1 WHERE q.id = :id")
    int incrementViewCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Question q SET q.likeCount = q.likeCount + 1 WHERE q.id = :id")
    int incrementLikeCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Question q SET q.likeCount = CASE WHEN q.likeCount > 0 THEN q.likeCount - 1 ELSE 0 END WHERE q.id = :id")
    int decrementLikeCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Question q SET q.answerCount = q.answerCount + 1 WHERE q.id = :id")
    int incrementAnswerCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Question q SET q.answerCount = CASE WHEN q.answerCount > 0 THEN q.answerCount - 1 ELSE 0 END WHERE q.id = :id")
    int decrementAnswerCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Question q SET q.isResolved = true WHERE q.id = :id")
    int markAsResolved(@Param("id") Long id);
}
