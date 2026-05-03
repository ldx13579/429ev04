package com.cropscience.service;

import com.cropscience.entity.AgriculturalReminder;
import com.cropscience.entity.Crop;
import com.cropscience.entity.CropRegion;
import com.cropscience.entity.Region;
import com.cropscience.repository.AgriculturalReminderRepository;
import com.cropscience.repository.CropRegionRepository;
import com.cropscience.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlantingGuideService {
    
    private final RegionRepository regionRepository;
    private final CropRegionRepository cropRegionRepository;
    private final AgriculturalReminderRepository agriculturalReminderRepository;
    
    public List<SuitableCropInfo> getSuitableCropsForMonth(Long regionId, int month) {
        List<CropRegion> allCrops = cropRegionRepository.findByRegionIdOrderedBySuitability(regionId);
        List<SuitableCropInfo> result = new ArrayList<>();
        
        for (CropRegion cr : allCrops) {
            if (isSuitableForMonth(cr, month)) {
                SuitableCropInfo info = new SuitableCropInfo(
                    cr.getCrop(),
                    cr,
                    getSuitabilityText(cr.getSuitability())
                );
                result.add(info);
            }
        }
        
        return result;
    }
    
    public List<SuitableCropInfo> getSuitableCropsForCurrentMonth(Long regionId) {
        int currentMonth = LocalDate.now().getMonthValue();
        return getSuitableCropsForMonth(regionId, currentMonth);
    }
    
    public List<AgriculturalReminder> getRemindersForMonth(Long regionId, int month) {
        Optional<Region> regionOpt = regionRepository.findById(regionId);
        
        if (regionOpt.isEmpty()) {
            return agriculturalReminderRepository.findGeneralReminders(month);
        }
        
        Region region = regionOpt.get();
        
        List<AgriculturalReminder> matchedReminders = agriculturalReminderRepository.findMatchingReminders(
            month,
            region.getClimateZone(),
            region.getLatitudeZone()
        );
        
        if (matchedReminders != null && !matchedReminders.isEmpty()) {
            return matchedReminders;
        }
        
        return agriculturalReminderRepository.findGeneralReminders(month);
    }
    
    public List<String> getNextMonthReminders(Long regionId) {
        LocalDate today = LocalDate.now();
        int nextMonth = today.plusMonths(1).getMonthValue();
        
        List<String> reminders = new ArrayList<>();
        
        List<AgriculturalReminder> dbReminders = getRemindersForMonth(regionId, nextMonth);
        
        if (dbReminders != null && !dbReminders.isEmpty()) {
            for (AgriculturalReminder ar : dbReminders) {
                StringBuilder sb = new StringBuilder();
                
                if (ar.getContent() != null && !ar.getContent().isEmpty()) {
                    sb.append("【").append(ar.getMonthName()).append("农事提醒】")
                      .append(ar.getContent());
                    reminders.add(sb.toString());
                }
                
                if (ar.getKeyTasks() != null && !ar.getKeyTasks().isEmpty()) {
                    reminders.add("★ 重点任务：" + ar.getKeyTasks());
                }
                
                if (ar.getPestControl() != null && !ar.getPestControl().isEmpty()) {
                    reminders.add("○ 病虫害防治：" + ar.getPestControl());
                }
                
                if (ar.getWeatherNotes() != null && !ar.getWeatherNotes().isEmpty()) {
                    reminders.add("△ 气象注意：" + ar.getWeatherNotes());
                }
                
                if (ar.getSowingCrops() != null && !ar.getSowingCrops().isEmpty()) {
                    reminders.add("◆ 适宜播种：" + ar.getSowingCrops());
                }
                
                if (ar.getHarvestingCrops() != null && !ar.getHarvestingCrops().isEmpty()) {
                    reminders.add("◇ 收获作物：" + ar.getHarvestingCrops());
                }
            }
        } else {
            reminders.add("【" + getMonthName(nextMonth) + "农事提醒】根据当地气候调整种植计划");
        }
        
        List<CropRegion> nextMonthCrops = getSuitableCropsForMonth(regionId, nextMonth);
        if (!nextMonthCrops.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("下月适合种植的作物：");
            for (int i = 0; i < Math.min(5, nextMonthCrops.size()); i++) {
                if (i > 0) sb.append("、");
                sb.append(nextMonthCrops.get(i).getCrop().getName());
            }
            if (nextMonthCrops.size() > 5) {
                sb.append("等");
            }
            reminders.add(sb.toString());
        }
        
        Optional<Region> regionOpt = regionRepository.findById(regionId);
        String regionInfo = "";
        if (regionOpt.isPresent()) {
            Region region = regionOpt.get();
            if (region.getClimateZone() != null) {
                regionInfo += "【" + region.getClimateZone().getDisplayName() + "】";
            }
            if (region.getLatitudeZone() != null) {
                regionInfo += "【" + region.getLatitudeZone().getDisplayName() + "】";
            }
        }
        if (!regionInfo.isEmpty()) {
            reminders.add("您所在区域：" + regionInfo + "，以上提醒已根据您所在区域气候特点优化");
        }
        
        reminders.add("请根据当地实际天气情况调整种植计划，注意防范极端天气影响。");
        
        return reminders;
    }
    
    public PlantingGuide getPlantingGuide(Long regionId) {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        int currentYear = today.getYear();
        
        List<SuitableCropInfo> currentMonthCrops = getSuitableCropsForCurrentMonth(regionId);
        List<String> nextMonthReminders = getNextMonthReminders(regionId);
        List<AgriculturalReminder> currentMonthDbReminders = getRemindersForMonth(regionId, currentMonth);
        
        Optional<Region> regionOpt = regionRepository.findById(regionId);
        String regionName = regionOpt.map(Region::getName).orElse("该地区");
        
        return new PlantingGuide(
            currentYear,
            currentMonth,
            regionName,
            currentMonthCrops,
            nextMonthReminders,
            currentMonthDbReminders,
            regionOpt.orElse(null)
        );
    }
    
    private boolean isSuitableForMonth(CropRegion cropRegion, int month) {
        String sowingMonths = cropRegion.getSowingMonths();
        
        if (sowingMonths == null || sowingMonths.isEmpty()) {
            return switch (month) {
                case 3, 4, 5 -> true;
                default -> false;
            };
        }
        
        String[] monthRanges = sowingMonths.split(",");
        for (String range : monthRanges) {
            range = range.trim();
            if (range.contains("-")) {
                String[] parts = range.split("-");
                try {
                    int start = parseMonth(parts[0].trim());
                    int end = parseMonth(parts[1].trim());
                    if (isMonthInRange(month, start, end)) {
                        return true;
                    }
                } catch (NumberFormatException e) {
                }
            } else {
                try {
                    int m = parseMonth(range);
                    if (m == month) {
                        return true;
                    }
                } catch (NumberFormatException e) {
                }
            }
        }
        
        return false;
    }
    
    private int parseMonth(String monthStr) {
        monthStr = monthStr.toLowerCase();
        return switch (monthStr) {
            case "一月", "1月", "1" -> 1;
            case "二月", "2月", "2" -> 2;
            case "三月", "3月", "3" -> 3;
            case "四月", "4月", "4" -> 4;
            case "五月", "5月", "5" -> 5;
            case "六月", "6月", "6" -> 6;
            case "七月", "7月", "7" -> 7;
            case "八月", "8月", "8" -> 8;
            case "九月", "9月", "9" -> 9;
            case "十月", "10月", "10" -> 10;
            case "十一月", "11月", "11" -> 11;
            case "十二月", "12月", "12" -> 12;
            default -> Integer.parseInt(monthStr);
        };
    }
    
    private boolean isMonthInRange(int month, int start, int end) {
        if (start <= end) {
            return month >= start && month <= end;
        } else {
            return month >= start || month <= end;
        }
    }
    
    private String getMonthName(int month) {
        return switch (month) {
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
            default -> month + "月";
        };
    }
    
    public String getSuitabilityText(CropRegion.SuitabilityLevel level) {
        return switch (level) {
            case HIGHLY_RECOMMENDED -> "高度推荐";
            case RECOMMENDED -> "推荐";
            case SUITABLE -> "适宜";
            case NOT_RECOMMENDED -> "不推荐";
        };
    }
    
    public static class SuitableCropInfo {
        private final Crop crop;
        private final CropRegion cropRegion;
        private final String suitabilityText;
        
        public SuitableCropInfo(Crop crop, CropRegion cropRegion, String suitabilityText) {
            this.crop = crop;
            this.cropRegion = cropRegion;
            this.suitabilityText = suitabilityText;
        }
        
        public Crop getCrop() { return crop; }
        public CropRegion getCropRegion() { return cropRegion; }
        public String getSuitabilityText() { return suitabilityText; }
        
        public String getCropName() { return crop.getName(); }
        public String getSowingPeriod() { return cropRegion.getSowingPeriod(); }
        public String getHarvestPeriod() { return cropRegion.getHarvestPeriod(); }
        public String getCultivationNotes() { return cropRegion.getCultivationNotes(); }
        public Double getHistoricalYield() { return cropRegion.getHistoricalYield(); }
        public Double getMarketPrice() { return cropRegion.getMarketPrice(); }
    }
    
    public static class PlantingGuide {
        private final int year;
        private final int month;
        private final String regionName;
        private final List<SuitableCropInfo> suitableCrops;
        private final List<String> nextMonthReminders;
        private final List<AgriculturalReminder> currentMonthReminders;
        private final Region region;
        
        public PlantingGuide(int year, int month, String regionName, 
                            List<SuitableCropInfo> suitableCrops, 
                            List<String> nextMonthReminders,
                            List<AgriculturalReminder> currentMonthReminders,
                            Region region) {
            this.year = year;
            this.month = month;
            this.regionName = regionName;
            this.suitableCrops = suitableCrops;
            this.nextMonthReminders = nextMonthReminders;
            this.currentMonthReminders = currentMonthReminders;
            this.region = region;
        }
        
        public int getYear() { return year; }
        public int getMonth() { return month; }
        public String getRegionName() { return regionName; }
        public List<SuitableCropInfo> getSuitableCrops() { return suitableCrops; }
        public List<String> getNextMonthReminders() { return nextMonthReminders; }
        public List<AgriculturalReminder> getCurrentMonthReminders() { return currentMonthReminders; }
        public Region getRegion() { return region; }
        
        public String getMonthName() {
            return switch (month) {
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
                default -> month + "月";
            };
        }
        
        public String getClimateZoneDisplay() {
            if (region != null && region.getClimateZone() != null) {
                return region.getClimateZone().getDisplayName();
            }
            return "";
        }
        
        public String getLatitudeZoneDisplay() {
            if (region != null && region.getLatitudeZone() != null) {
                return region.getLatitudeZone().getDisplayName();
            }
            return "";
        }
    }
}
