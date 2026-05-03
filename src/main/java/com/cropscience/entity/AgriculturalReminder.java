package com.cropscience.entity;

import com.cropscience.entity.Region.ClimateZone;
import com.cropscience.entity.Region.LatitudeZone;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "agricultural_reminders")
public class AgriculturalReminder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private ClimateZone climateZone;
    
    @Enumerated(EnumType.STRING)
    private LatitudeZone latitudeZone;
    
    private Integer month;
    
    @Column(length = 100)
    private String monthName;
    
    @Column(length = 3000)
    private String content;
    
    @Column(length = 3000)
    private String keyTasks;
    
    @Column(length = 2000)
    private String pestControl;
    
    @Column(length = 2000)
    private String weatherNotes;
    
    @Column(length = 2000)
    private String sowingCrops;
    
    @Column(length = 2000)
    private String harvestingCrops;
    
    private Integer sortOrder;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum ReminderType {
        GENERAL("通用农事"),
        SOWING("播种指导"),
        MANAGEMENT("田间管理"),
        HARVEST("收获提醒"),
        PEST_CONTROL("病虫害防治"),
        WEATHER("气象提醒");
        
        private final String displayName;
        
        ReminderType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() { return displayName; }
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (sortOrder == null) sortOrder = 0;
        if (month != null) {
            monthName = getMonthName(month);
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (month != null) {
            monthName = getMonthName(month);
        }
    }
    
    private String getMonthName(int m) {
        return switch (m) {
            case 1 -> "一月";
            case 2 -> "二月";
            case 3 -> "三月";
            case 4 -> "四月";
            case 5 -> "五月";
            case 6 -> "六月";
            case 7 -> "七月";
            case 8 -> "八月";
            case 9 -> "九月";
            case 10 -> "十月";
            case 11 -> "十一月";
            case 12 -> "十二月";
            default -> m + "月";
        };
    }
    
    public boolean matchesRegion(Region region) {
        if (region == null) {
            return false;
        }
        
        boolean climateMatch = false;
        boolean latitudeMatch = false;
        
        if (this.climateZone == null) {
            climateMatch = true;
        } else if (region.getClimateZone() != null) {
            climateMatch = this.climateZone == region.getClimateZone();
        }
        
        if (this.latitudeZone == null) {
            latitudeMatch = true;
        } else if (region.getLatitudeZone() != null) {
            latitudeMatch = this.latitudeZone == region.getLatitudeZone();
        }
        
        return climateMatch && latitudeMatch;
    }
}
