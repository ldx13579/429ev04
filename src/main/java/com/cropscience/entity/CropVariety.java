package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "crop_varieties")
public class CropVariety {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;
    
    @Column(nullable = false)
    private String varietyName;
    
    @Column(length = 100)
    private String varietyCode;
    
    private String varietyType;
    
    @Column(length = 1000)
    private String description;
    
    private String origin;
    
    private Integer maturityDays;
    
    private Double yieldFactor;
    
    private Double diseaseResistanceFactor;
    
    private Double stressToleranceFactor;
    
    private Double qualityFactor;
    
    @Column(length = 500)
    private String suitableRegions;
    
    @Column(length = 2000)
    private String cultivationPoints;
    
    @Column(length = 2000)
    private String features;
    
    private Boolean isRecommended;
    
    private Integer sortOrder;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum VarietyType {
        TRADITIONAL("传统品种", 0.95),
        CONVENTIONAL("常规品种", 1.0),
        IMPROVED("改良品种", 1.08),
        QUALITY("优质品种", 1.05),
        HYBRID("杂交品种", 1.15),
        SUPER("超级品种", 1.2),
        GM("转基因品种", 1.1);
        
        private final String displayName;
        private final Double defaultFactor;
        
        VarietyType(String displayName, Double defaultFactor) {
            this.displayName = displayName;
            this.defaultFactor = defaultFactor;
        }
        
        public String getDisplayName() { return displayName; }
        public Double getDefaultFactor() { return defaultFactor; }
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) sortOrder = 0;
        if (isRecommended == null) isRecommended = false;
        if (yieldFactor == null) yieldFactor = 1.0;
        if (diseaseResistanceFactor == null) diseaseResistanceFactor = 1.0;
        if (stressToleranceFactor == null) stressToleranceFactor = 1.0;
        if (qualityFactor == null) qualityFactor = 1.0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public double getEffectiveYieldFactor() {
        if (yieldFactor != null && yieldFactor > 0) {
            return yieldFactor;
        }
        if (varietyType != null) {
            for (VarietyType type : VarietyType.values()) {
                if (type.name().equalsIgnoreCase(varietyType)) {
                    return type.getDefaultFactor();
                }
            }
        }
        return 1.0;
    }
}
