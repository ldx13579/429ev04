package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "answers")
public class Answer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @Column(nullable = false, length = 3000)
    private String content;
    
    @Column(nullable = false)
    private String userId;
    
    private String userName;
    
    private String userAvatar;
    
    private Boolean isExpert;
    
    private Integer likeCount;
    
    private Boolean isAccepted;
    
    private LocalDateTime acceptedAt;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (likeCount == null) likeCount = 0;
        if (isAccepted == null) isAccepted = false;
        if (isExpert == null) isExpert = false;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
