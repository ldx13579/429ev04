package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "regions")
public class Region {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 10)
    private String code;
    
    @Enumerated(EnumType.STRING)
    private RegionType type;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Region parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<Region> children = new ArrayList<>();
    
    @OneToMany(mappedBy = "region", cascade = CascadeType.ALL)
    private List<CropRegion> cropRegions = new ArrayList<>();
    
    private String climateZone;
    
    private String averageTemperature;
    
    private String annualRainfall;
    
    private String soilType;
    
    @Column(length = 1000)
    private String description;
    
    private Integer sortOrder;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum RegionType {
        PROVINCE,
        CLIMATE_ZONE,
        CITY
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) sortOrder = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
