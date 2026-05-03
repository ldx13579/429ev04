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
    
    @Enumerated(EnumType.STRING)
    private ClimateZone climateZone;
    
    @Enumerated(EnumType.STRING)
    private LatitudeZone latitudeZone;
    
    private Double latitude;
    
    private Double longitude;
    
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
    
    public enum ClimateZone {
        TROPICAL("热带", "终年高温多雨"),
        SUBTROPICAL("亚热带", "夏季高温多雨，冬季温和少雨"),
        TEMPERATE("温带", "四季分明，冬冷夏热"),
        COLD_TEMPERATE("寒温带", "冬季漫长寒冷，夏季短促"),
        PLATEAU("高原气候区", "气温低，昼夜温差大");
        
        private final String displayName;
        private final String description;
        
        ClimateZone(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
    }
    
    public enum LatitudeZone {
        LOW_LATITUDE("低纬度", "0°-23.5°", "热带、亚热带地区"),
        MID_LOW_LATITUDE("中低纬度", "23.5°-35°", "亚热带向温带过渡"),
        MID_LATITUDE("中纬度", "35°-55°", "温带地区"),
        HIGH_LATITUDE("高纬度", "55°-90°", "寒温带、极地地区");
        
        private final String displayName;
        private final String range;
        private final String description;
        
        LatitudeZone(String displayName, String range, String description) {
            this.displayName = displayName;
            this.range = range;
            this.description = description;
        }
        
        public String getDisplayName() { return displayName; }
        public String getRange() { return range; }
        public String getDescription() { return description; }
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
