package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "quizzes")
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private QuizType type;
    
    @Enumerated(EnumType.STRING)
    private QuizDifficulty difficulty;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id")
    private Crop relatedCrop;
    
    @Column(nullable = false, length = 500)
    private String question;
    
    private String imageUrl;
    
    @Column(length = 1000)
    private String description;
    
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<QuizOption> options = new ArrayList<>();
    
    @Column(nullable = false)
    private Integer correctOptionIndex;
    
    @Column(length = 500)
    private String explanation;
    
    private Integer points;
    
    private Boolean isActive;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum QuizType {
        IMAGE_RECOGNITION,
        FEATURE_DESCRIPTION,
        KNOWLEDGE_QUESTION
    }
    
    public enum QuizDifficulty {
        EASY,
        MEDIUM,
        HARD
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (points == null) points = 10;
        if (isActive == null) isActive = true;
        if (difficulty == null) difficulty = QuizDifficulty.MEDIUM;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
