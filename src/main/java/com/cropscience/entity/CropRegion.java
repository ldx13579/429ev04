package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "crop_regions")
public class CropRegion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;
    
    @Enumerated(EnumType.STRING)
    private SuitabilityLevel suitability;
    
    private String recommendedVarieties;
    
    private String sowingPeriod;
    
    private String harvestPeriod;
    
    @Column(length = 2000)
    private String cultivationNotes;
    
    @Column(length = 2000)
    private String climateNotes;
    
    @Column(length = 2000)
    private String soilNotes;
    
    @Column(length = 2000)
    private String pestDiseaseNotes;
    
    @Column(length = 2000)
    private String precautions;
    
    private String sowingMonths;
    
    private Double historicalYield;
    
    private Double marketPrice;
    
    private Double weatherFactorBase;
    
    private Double yieldOptimisticFactor;
    
    private Double yieldConservativeFactor;
    
    private Integer sortOrder;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum SuitabilityLevel {
        HIGHLY_RECOMMENDED,
        RECOMMENDED,
        SUITABLE,
        NOT_RECOMMENDED
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) sortOrder = 0;
        if (suitability == null) suitability = SuitabilityLevel.SUITABLE;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
