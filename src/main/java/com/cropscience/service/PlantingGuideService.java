package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropRegion;
import com.cropscience.entity.Region;
import com.cropscience.repository.CropRegionRepository;
import com.cropscience.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlantingGuideService {
    
    private final RegionRepository regionRepository;
    private final CropRegionRepository cropRegionRepository;
    
    private static final String[][] SEASONAL_REMINDERS = {
        {"一月", "冬耕深翻，消灭越冬虫源；做好大棚保温；准备春播种子"},
        {"二月", "早春蔬菜播种育苗；大棚黄瓜、番茄定植；注意防寒保暖"},
        {"三月", "春播大忙季节；露地蔬菜播种；大棚管理加强通风"},
        {"四月", "露地蔬菜定植；中耕除草；注意防治蚜虫、红蜘蛛"},
        {"五月", "春夏蔬菜管理；浇水追肥；病虫害防治高峰期"},
        {"六月", "夏收夏种；蔬菜采收旺季；注意排涝防旱"},
        {"七月", "高温季节管理；遮阳降温；秋菜播种育苗"},
        {"八月", "秋菜播种定植；抗旱保苗；病虫害防治"},
        {"九月", "秋菜管理；播种越冬蔬菜；病虫害防治"},
        {"十月", "秋收秋种；越冬蔬菜定植；施基肥"},
        {"十一月", "越冬蔬菜管理；大棚保温；冬季蔬菜播种"},
        {"十二月", "冬季管理；大棚蔬菜防冻；总结全年生产"}
    };
    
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
    
    public List<String> getNextMonthReminders(Long regionId) {
        LocalDate today = LocalDate.now();
        int nextMonth = today.plusMonths(1).getMonthValue();
        int currentYear = today.getYear();
        
        List<String> reminders = new ArrayList<>();
        
        String seasonalReminder = SEASONAL_REMINDERS[nextMonth - 1][1];
        reminders.add("【" + SEASONAL_REMINDERS[nextMonth - 1][0] + "农事提醒】" + seasonalReminder);
        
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
        
        reminders.add("请根据当地实际天气情况调整种植计划，注意防范倒春寒或秋旱等极端天气。");
        
        return reminders;
    }
    
    public PlantingGuide getPlantingGuide(Long regionId) {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        int currentYear = today.getYear();
        
        List<SuitableCropInfo> currentMonthCrops = getSuitableCropsForCurrentMonth(regionId);
        List<String> nextMonthReminders = getNextMonthReminders(regionId);
        
        Optional<Region> regionOpt = regionRepository.findById(regionId);
        String regionName = regionOpt.map(Region::getName).orElse("该地区");
        
        return new PlantingGuide(
            currentYear,
            currentMonth,
            regionName,
            currentMonthCrops,
            nextMonthReminders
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
        
        public PlantingGuide(int year, int month, String regionName, 
                            List<SuitableCropInfo> suitableCrops, 
                            List<String> nextMonthReminders) {
            this.year = year;
            this.month = month;
            this.regionName = regionName;
            this.suitableCrops = suitableCrops;
            this.nextMonthReminders = nextMonthReminders;
        }
        
        public int getYear() { return year; }
        public int getMonth() { return month; }
        public String getRegionName() { return regionName; }
        public List<SuitableCropInfo> getSuitableCrops() { return suitableCrops; }
        public List<String> getNextMonthReminders() { return nextMonthReminders; }
        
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
    }
}
