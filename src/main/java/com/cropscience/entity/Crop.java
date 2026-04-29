package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "crops")
public class Crop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    private String pinyin;
    private String pinyinFirstLetter;
    
    @Column(length = 2000)
    private String pinyinVariants;
    
    private String scientificName;
    private String family;
    private String genus;
    
    @ManyToOne
    @JoinColumn(name = "category_id")
    private CropCategory category;
    
    @Column(length = 2000)
    private String introduction;
    
    private String imageUrl;
    
    private String growthCycle;
    private Integer growthDays;
    
    private String mainRegions;
    
    private String suitableSeasons;
    
    private String uses;
    
    private String nutritionalValue;
    
    @OneToMany(mappedBy = "crop", cascade = CascadeType.ALL)
    private List<Disease> diseases = new ArrayList<>();
    
    @OneToMany(mappedBy = "crop", cascade = CascadeType.ALL)
    private List<Pest> pests = new ArrayList<>();
    
    private Integer viewCount;
    private Integer favoriteCount;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (viewCount == null) viewCount = 0;
        if (favoriteCount == null) favoriteCount = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
