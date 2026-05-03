package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "pests")
public class Pest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    private String alias;
    private String scientificName;
    
    @ManyToOne
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;
    
    @Column(length = 3000)
    private String symptoms;
    
    private String symptomImageUrl;
    
    @Column(length = 1000)
    private String appearance;
    
    @Column(length = 2000)
    private String occurrencePattern;
    
    @Column(length = 3000)
    private String preventionMethods;
    
    @Column(length = 2000)
    private String controlMethods;
    
    @Column(length = 2000)
    private String greenControlMethods;
    
    @Column(length = 3000)
    private String folkRemedies;
    
    @Column(length = 500)
    private String folkRemedySources;
    
    private Integer severityLevel;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
