package com.cropscience.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_wallpapers")
public class UserWallpaper {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallpaper_id", nullable = false)
    private Wallpaper wallpaper;
    
    private LocalDateTime unlockedAt;
    
    @PrePersist
    protected void onCreate() {
        unlockedAt = LocalDateTime.now();
    }
}
