package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropRegion;
import com.cropscience.repository.CropRegionRepository;
import com.cropscience.repository.CropRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class YieldEstimationService {
    
    private final CropRepository cropRepository;
    private final CropRegionRepository cropRegionRepository;
    
    private static final double DEFAULT_HISTORICAL_YIELD = 500.0;
    private static final double DEFAULT_MARKET_PRICE = 3.0;
    private static final double DEFAULT_WEATHER_FACTOR = 1.0;
    private static final double DEFAULT_OPTIMISTIC_FACTOR = 1.2;
    private static final double DEFAULT_CONSERVATIVE_FACTOR = 0.85;
    
    public YieldEstimation estimateYield(Long cropId, Long regionId, 
                                          double plantingAreaMu, String variety) {
        return estimateYield(cropId, regionId, plantingAreaMu, variety, null, null);
    }
    
    public YieldEstimation estimateYield(Long cropId, Long regionId,
                                          double plantingAreaMu, String variety,
                                          Double temperatureDeviation, Double rainfallDeviation) {
        
        Optional<Crop> cropOpt = cropRepository.findById(cropId);
        if (cropOpt.isEmpty()) {
            return createDefaultEstimation(plantingAreaMu, "未知作物");
        }
        
        Crop crop = cropOpt.get();
        
        Optional<CropRegion> cropRegionOpt = findCropRegion(cropId, regionId);
        
        double historicalYield = DEFAULT_HISTORICAL_YIELD;
        double marketPrice = DEFAULT_MARKET_PRICE;
        double weatherFactorBase = DEFAULT_WEATHER_FACTOR;
        double optimisticFactor = DEFAULT_OPTIMISTIC_FACTOR;
        double conservativeFactor = DEFAULT_CONSERVATIVE_FACTOR;
        
        if (cropRegionOpt.isPresent()) {
            CropRegion cr = cropRegionOpt.get();
            if (cr.getHistoricalYield() != null && cr.getHistoricalYield() > 0) {
                historicalYield = cr.getHistoricalYield();
            }
            if (cr.getMarketPrice() != null && cr.getMarketPrice() > 0) {
                marketPrice = cr.getMarketPrice();
            }
            if (cr.getWeatherFactorBase() != null) {
                weatherFactorBase = cr.getWeatherFactorBase();
            }
            if (cr.getYieldOptimisticFactor() != null) {
                optimisticFactor = cr.getYieldOptimisticFactor();
            }
            if (cr.getYieldConservativeFactor() != null) {
                conservativeFactor = cr.getYieldConservativeFactor();
            }
        }
        
        double dynamicWeatherFactor = calculateWeatherFactor(weatherFactorBase, 
                                                               temperatureDeviation, 
                                                               rainfallDeviation);
        
        variety = (variety == null || variety.isEmpty()) ? "常规品种" : variety;
        double varietyFactor = getVarietyFactor(variety);
        
        double baseYieldPerMu = historicalYield * varietyFactor;
        
        double optimisticYieldPerMu = baseYieldPerMu * optimisticFactor * dynamicWeatherFactor;
        double normalYieldPerMu = baseYieldPerMu * dynamicWeatherFactor;
        double conservativeYieldPerMu = baseYieldPerMu * conservativeFactor * dynamicWeatherFactor;
        
        double optimisticTotalYield = optimisticYieldPerMu * plantingAreaMu;
        double normalTotalYield = normalYieldPerMu * plantingAreaMu;
        double conservativeTotalYield = conservativeYieldPerMu * plantingAreaMu;
        
        double optimisticRevenue = optimisticTotalYield * marketPrice;
        double normalRevenue = normalTotalYield * marketPrice;
        double conservativeRevenue = conservativeTotalYield * marketPrice;
        
        EstimateScenario optimistic = new EstimateScenario(
            "乐观",
            String.format("风调雨顺，作物生长良好，单产较平均值高%.0f%%", 
                          (optimisticFactor - 1) * 100),
            optimisticYieldPerMu,
            optimisticTotalYield,
            optimisticRevenue,
            marketPrice
        );
        
        EstimateScenario normal = new EstimateScenario(
            "一般",
            "正常气候条件，作物生长符合预期",
            normalYieldPerMu,
            normalTotalYield,
            normalRevenue,
            marketPrice
        );
        
        EstimateScenario conservative = new EstimateScenario(
            "保守",
            String.format("气候条件一般，可能存在不利因素，单产较平均值低%.0f%%", 
                          (1 - conservativeFactor) * 100),
            conservativeYieldPerMu,
            conservativeTotalYield,
            conservativeRevenue,
            marketPrice
        );
        
        return new YieldEstimation(
            crop,
            variety,
            plantingAreaMu,
            historicalYield,
            marketPrice,
            dynamicWeatherFactor,
            optimistic,
            normal,
            conservative
        );
    }
    
    private Optional<CropRegion> findCropRegion(Long cropId, Long regionId) {
        if (regionId == null) {
            return Optional.empty();
        }
        return cropRegionRepository.findAll().stream()
            .filter(cr -> cr.getCrop() != null && cr.getCrop().getId().equals(cropId)
                       && cr.getRegion() != null && cr.getRegion().getId().equals(regionId))
            .findFirst();
    }
    
    private double calculateWeatherFactor(double baseFactor, 
                                           Double temperatureDeviation, 
                                           Double rainfallDeviation) {
        double factor = baseFactor;
        
        if (temperatureDeviation != null) {
            if (temperatureDeviation > 5) {
                factor *= 0.9;
            } else if (temperatureDeviation < -5) {
                factor *= 0.85;
            } else if (Math.abs(temperatureDeviation) <= 2) {
                factor *= 1.05;
            }
        }
        
        if (rainfallDeviation != null) {
            if (rainfallDeviation > 30) {
                factor *= 0.85;
            } else if (rainfallDeviation < -30) {
                factor *= 0.8;
            } else if (Math.abs(rainfallDeviation) <= 10) {
                factor *= 1.03;
            }
        }
        
        return Math.max(0.5, Math.min(1.5, factor));
    }
    
    private double getVarietyFactor(String variety) {
        String lower = variety.toLowerCase();
        if (lower.contains("杂交") || lower.contains("hybrid") || lower.contains("超级")) {
            return 1.15;
        } else if (lower.contains("优质") || lower.contains("改良")) {
            return 1.1;
        } else if (lower.contains("传统") || lower.contains("老品种")) {
            return 0.9;
        }
        return 1.0;
    }
    
    private YieldEstimation createDefaultEstimation(double plantingAreaMu, String cropName) {
        EstimateScenario optimistic = new EstimateScenario(
            "乐观", "风调雨顺，作物生长良好",
            DEFAULT_HISTORICAL_YIELD * 1.2,
            DEFAULT_HISTORICAL_YIELD * 1.2 * plantingAreaMu,
            DEFAULT_HISTORICAL_YIELD * 1.2 * plantingAreaMu * DEFAULT_MARKET_PRICE,
            DEFAULT_MARKET_PRICE
        );
        
        EstimateScenario normal = new EstimateScenario(
            "一般", "正常气候条件",
            DEFAULT_HISTORICAL_YIELD,
            DEFAULT_HISTORICAL_YIELD * plantingAreaMu,
            DEFAULT_HISTORICAL_YIELD * plantingAreaMu * DEFAULT_MARKET_PRICE,
            DEFAULT_MARKET_PRICE
        );
        
        EstimateScenario conservative = new EstimateScenario(
            "保守", "气候条件一般",
            DEFAULT_HISTORICAL_YIELD * 0.85,
            DEFAULT_HISTORICAL_YIELD * 0.85 * plantingAreaMu,
            DEFAULT_HISTORICAL_YIELD * 0.85 * plantingAreaMu * DEFAULT_MARKET_PRICE,
            DEFAULT_MARKET_PRICE
        );
        
        return new YieldEstimation(null, "未知品种", plantingAreaMu,
                                    DEFAULT_HISTORICAL_YIELD, DEFAULT_MARKET_PRICE, 1.0,
                                    optimistic, normal, conservative);
    }
    
    public static class EstimateScenario {
        private final String level;
        private final String description;
        private final double yieldPerMu;
        private final double totalYield;
        private final double revenue;
        private final double unitPrice;
        
        public EstimateScenario(String level, String description,
                                double yieldPerMu, double totalYield,
                                double revenue, double unitPrice) {
            this.level = level;
            this.description = description;
            this.yieldPerMu = yieldPerMu;
            this.totalYield = totalYield;
            this.revenue = revenue;
            this.unitPrice = unitPrice;
        }
        
        public String getLevel() { return level; }
        public String getDescription() { return description; }
        public double getYieldPerMu() { return yieldPerMu; }
        public double getTotalYield() { return totalYield; }
        public double getRevenue() { return revenue; }
        public double getUnitPrice() { return unitPrice; }
        
        public String getYieldPerMuFormatted() {
            return String.format("%.1f", yieldPerMu);
        }
        
        public String getTotalYieldFormatted() {
            if (totalYield >= 1000) {
                return String.format("%.2f吨", totalYield / 1000);
            }
            return String.format("%.0f公斤", totalYield);
        }
        
        public String getRevenueFormatted() {
            if (revenue >= 10000) {
                return String.format("%.2f万元", revenue / 10000);
            }
            return String.format("%.0f元", revenue);
        }
        
        public String getLevelColor() {
            return switch (level) {
                case "乐观" -> "#2e7d32";
                case "一般" -> "#0277bd";
                case "保守" -> "#ef6c00";
                default -> "#757575";
            };
        }
    }
    
    public static class YieldEstimation {
        private final Crop crop;
        private final String variety;
        private final double plantingAreaMu;
        private final double historicalYield;
        private final double marketPrice;
        private final double weatherFactor;
        private final EstimateScenario optimistic;
        private final EstimateScenario normal;
        private final EstimateScenario conservative;
        private final LocalDate estimateDate;
        
        public YieldEstimation(Crop crop, String variety, double plantingAreaMu,
                                double historicalYield, double marketPrice, double weatherFactor,
                                EstimateScenario optimistic, EstimateScenario normal,
                                EstimateScenario conservative) {
            this.crop = crop;
            this.variety = variety;
            this.plantingAreaMu = plantingAreaMu;
            this.historicalYield = historicalYield;
            this.marketPrice = marketPrice;
            this.weatherFactor = weatherFactor;
            this.optimistic = optimistic;
            this.normal = normal;
            this.conservative = conservative;
            this.estimateDate = LocalDate.now();
        }
        
        public Crop getCrop() { return crop; }
        public String getVariety() { return variety; }
        public double getPlantingAreaMu() { return plantingAreaMu; }
        public double getHistoricalYield() { return historicalYield; }
        public double getMarketPrice() { return marketPrice; }
        public double getWeatherFactor() { return weatherFactor; }
        public EstimateScenario getOptimistic() { return optimistic; }
        public EstimateScenario getNormal() { return normal; }
        public EstimateScenario getConservative() { return conservative; }
        public LocalDate getEstimateDate() { return estimateDate; }
        
        public String getCropName() {
            return crop != null ? crop.getName() : "未知作物";
        }
        
        public String getPlantingAreaFormatted() {
            return String.format("%.2f", plantingAreaMu);
        }
        
        public double getMaxRevenue() {
            return optimistic.getRevenue();
        }
        
        public double getMinRevenue() {
            return conservative.getRevenue();
        }
        
        public double getRevenueRange() {
            return getMaxRevenue() - getMinRevenue();
        }
    }
}
