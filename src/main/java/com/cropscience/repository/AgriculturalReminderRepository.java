package com.cropscience.repository;

import com.cropscience.entity.AgriculturalReminder;
import com.cropscience.entity.Region.ClimateZone;
import com.cropscience.entity.Region.LatitudeZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgriculturalReminderRepository extends JpaRepository<AgriculturalReminder, Long> {
    
    List<AgriculturalReminder> findByMonthOrderBySortOrderAsc(Integer month);
    
    List<AgriculturalReminder> findByClimateZoneAndMonthOrderBySortOrderAsc(
        ClimateZone climateZone, Integer month
    );
    
    List<AgriculturalReminder> findByLatitudeZoneAndMonthOrderBySortOrderAsc(
        LatitudeZone latitudeZone, Integer month
    );
    
    List<AgriculturalReminder> findByClimateZoneAndLatitudeZoneAndMonthOrderBySortOrderAsc(
        ClimateZone climateZone, LatitudeZone latitudeZone, Integer month
    );
    
    @Query("SELECT ar FROM AgriculturalReminder ar WHERE ar.month = :month " +
           "AND (ar.climateZone = :climateZone OR ar.climateZone IS NULL) " +
           "AND (ar.latitudeZone = :latitudeZone OR ar.latitudeZone IS NULL) " +
           "ORDER BY ar.sortOrder ASC")
    List<AgriculturalReminder> findMatchingReminders(
        @Param("month") Integer month,
        @Param("climateZone") ClimateZone climateZone,
        @Param("latitudeZone") LatitudeZone latitudeZone
    );
    
    @Query("SELECT ar FROM AgriculturalReminder ar WHERE ar.month = :month " +
           "AND ar.climateZone IS NULL AND ar.latitudeZone IS NULL " +
           "ORDER BY ar.sortOrder ASC")
    List<AgriculturalReminder> findGeneralReminders(@Param("month") Integer month);
    
    Optional<AgriculturalReminder> findByClimateZoneAndLatitudeZoneAndMonth(
        ClimateZone climateZone, LatitudeZone latitudeZone, Integer month
    );
    
    long countByClimateZone(ClimateZone climateZone);
    
    long countByLatitudeZone(LatitudeZone latitudeZone);
    
    long countByMonth(Integer month);
}
