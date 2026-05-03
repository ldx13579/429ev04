package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(nullable = false, length = 3000)
    private String content;
    
    @Column(nullable = false)
    private String userId;
    
    private String userName;
    
    private String userAvatar;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id")
    private Crop relatedCrop;
    
    @Column(length = 50)
    private String category;
    
    private String imageUrl;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer answerCount;
    
    private Boolean isResolved;
    
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("isAccepted DESC, likeCount DESC, createdAt ASC")
    private List<Answer> answers = new ArrayList<>();
    
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuestionLike> likes = new ArrayList<>();
    
    @Enumerated(EnumType.STRING)
    private QuestionType type;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum QuestionType {
        PLANTING_ISSUE,
        VARIETY_IDENTIFICATION,
        DISEASE_DIAGNOSIS,
        PEST_CONTROL,
        OTHER
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (viewCount == null) viewCount = 0;
        if (likeCount == null) likeCount = 0;
        if (answerCount == null) answerCount = 0;
        if (isResolved == null) isResolved = false;
        if (type == null) type = QuestionType.OTHER;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
