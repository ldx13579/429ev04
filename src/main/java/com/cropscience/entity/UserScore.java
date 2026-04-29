package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_scores")
public class UserScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String userId;
    
    private String userName;
    
    private String userAvatar;
    
    private Integer totalScore;
    
    private Integer currentScore;
    
    private Integer quizzesCompleted;
    
    private Integer correctAnswers;
    
    private Integer incorrectAnswers;
    
    private Integer consecutiveCorrect;
    
    private Integer maxConsecutiveCorrect;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (totalScore == null) totalScore = 0;
        if (currentScore == null) currentScore = 0;
        if (quizzesCompleted == null) quizzesCompleted = 0;
        if (correctAnswers == null) correctAnswers = 0;
        if (incorrectAnswers == null) incorrectAnswers = 0;
        if (consecutiveCorrect == null) consecutiveCorrect = 0;
        if (maxConsecutiveCorrect == null) maxConsecutiveCorrect = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
