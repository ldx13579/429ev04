package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropRegion;
import com.cropscience.entity.CropVariety;
import com.cropscience.repository.CropRegionRepository;
import com.cropscience.repository.CropRepository;
import com.cropscience.repository.CropVarietyRepository;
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
    private final CropVarietyRepository cropVarietyRepository;
    
    private static final double DEFAULT_HISTORICAL_YIELD = 500.0;
    private static final double DEFAULT_MARKET_PRICE = 3.0;
    private static final double DEFAULT_WEATHER_FACTOR = 1.0;
    private static final double DEFAULT_OPTIMISTIC_FACTOR = 1.2;
    private static final double DEFAULT_CONSERVATIVE_FACTOR = 0.85;
    
    private static final double DEFAULT_TEMP_SENSITIVITY = 0.30;
    private static final double DEFAULT_RAIN_SENSITIVITY = 0.30;
    private static final double DEFAULT_SUNLIGHT_SENSITIVITY = 0.20;
    private static final double DEFAULT_WIND_SENSITIVITY = 0.20;
    
    public YieldEstimation estimateYield(Long cropId, Long regionId, 
                                          double plantingAreaMu, String variety) {
        return estimateYield(cropId, regionId, plantingAreaMu, variety, 
                             null, null, null, null);
    }
    
    public YieldEstimation estimateYield(Long cropId, Long regionId,
                                          double plantingAreaMu, String variety,
                                          Double temperatureDeviation, Double rainfallDeviation,
                                          Double sunlightHoursDeviation, Double windSpeedDeviation) {
        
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
        
        double tempSensitivity = DEFAULT_TEMP_SENSITIVITY;
        double rainSensitivity = DEFAULT_RAIN_SENSITIVITY;
        double sunlightSensitivity = DEFAULT_SUNLIGHT_SENSITIVITY;
        double windSensitivity = DEFAULT_WIND_SENSITIVITY;
        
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
            if (cr.getTemperatureSensitivity() != null) {
                tempSensitivity = cr.getTemperatureSensitivity();
            }
            if (cr.getRainfallSensitivity() != null) {
                rainSensitivity = cr.getRainfallSensitivity();
            }
            if (cr.getSunlightSensitivity() != null) {
                sunlightSensitivity = cr.getSunlightSensitivity();
            }
            if (cr.getWindSpeedSensitivity() != null) {
                windSensitivity = cr.getWindSpeedSensitivity();
            }
        }
        
        WeatherFactorInfo weatherInfo = calculateWeatherFactor(
            weatherFactorBase,
            tempSensitivity, rainSensitivity, sunlightSensitivity, windSensitivity,
            temperatureDeviation, rainfallDeviation, sunlightHoursDeviation, windSpeedDeviation
        );
        
        variety = (variety == null || variety.isEmpty()) ? "常规品种" : variety;
        VarietyFactorInfo varietyInfo = getVarietyFactor(cropId, variety);
        
        double baseYieldPerMu = historicalYield * varietyInfo.varietyFactor;
        
        double optimisticYieldPerMu = baseYieldPerMu * optimisticFactor * weatherInfo.totalFactor;
        double normalYieldPerMu = baseYieldPerMu * weatherInfo.totalFactor;
        double conservativeYieldPerMu = baseYieldPerMu * conservativeFactor * weatherInfo.totalFactor;
        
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
            weatherInfo.totalFactor,
            weatherInfo,
            varietyInfo,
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
    
    private WeatherFactorInfo calculateWeatherFactor(
            double baseFactor,
            double tempSensitivity, double rainSensitivity, 
            double sunlightSensitivity, double windSensitivity,
            Double temperatureDeviation, Double rainfallDeviation,
            Double sunlightHoursDeviation, Double windSpeedDeviation) {
        
        double totalFactor = baseFactor;
        StringBuilder factorDetail = new StringBuilder();
        
        double tempWeight = tempSensitivity / 
            (tempSensitivity + rainSensitivity + sunlightSensitivity + windSensitivity);
        double rainWeight = rainSensitivity / 
            (tempSensitivity + rainSensitivity + sunlightSensitivity + windSensitivity);
        double sunlightWeight = sunlightSensitivity / 
            (tempSensitivity + rainSensitivity + sunlightSensitivity + windSensitivity);
        double windWeight = windSensitivity / 
            (tempSensitivity + rainSensitivity + sunlightSensitivity + windSensitivity);
        
        if (temperatureDeviation != null) {
            double tempFactor = 1.0;
            String tempImpact = "正常";
            
            if (temperatureDeviation > 8) {
                tempFactor = 0.75;
                tempImpact = "严重高温";
            } else if (temperatureDeviation > 5) {
                tempFactor = 0.88;
                tempImpact = "高温";
            } else if (temperatureDeviation > 2) {
                tempFactor = 0.96;
                tempImpact = "偏热";
            } else if (temperatureDeviation >= -2) {
                tempFactor = 1.02;
                tempImpact = "适宜";
            } else if (temperatureDeviation > -5) {
                tempFactor = 0.95;
                tempImpact = "偏冷";
            } else if (temperatureDeviation > -8) {
                tempFactor = 0.85;
                tempImpact = "低温";
            } else {
                tempFactor = 0.70;
                tempImpact = "严重低温";
            }
            
            totalFactor *= Math.pow(tempFactor, tempWeight);
            factorDetail.append(String.format("温度偏差+%.1f℃，影响：%s(权重%.0f%%)；", 
                                 temperatureDeviation, tempImpact, tempWeight * 100));
        }
        
        if (rainfallDeviation != null) {
            double rainFactor = 1.0;
            String rainImpact = "正常";
            
            if (rainfallDeviation > 50) {
                rainFactor = 0.70;
                rainImpact = "严重洪涝";
            } else if (rainfallDeviation > 30) {
                rainFactor = 0.85;
                rainImpact = "多雨";
            } else if (rainfallDeviation > 10) {
                rainFactor = 0.95;
                rainImpact = "偏多";
            } else if (rainfallDeviation >= -10) {
                rainFactor = 1.02;
                rainImpact = "适宜";
            } else if (rainfallDeviation > -30) {
                rainFactor = 0.93;
                rainImpact = "偏少";
            } else if (rainfallDeviation > -50) {
                rainFactor = 0.80;
                rainImpact = "干旱";
            } else {
                rainFactor = 0.65;
                rainImpact = "严重干旱";
            }
            
            totalFactor *= Math.pow(rainFactor, rainWeight);
            factorDetail.append(String.format("降雨偏差+%.1f%%，影响：%s(权重%.0f%%)；", 
                                 rainfallDeviation, rainImpact, rainWeight * 100));
        }
        
        if (sunlightHoursDeviation != null) {
            double sunlightFactor = 1.0;
            String sunlightImpact = "正常";
            
            if (sunlightHoursDeviation > 30) {
                sunlightFactor = 1.08;
                sunlightImpact = "光照充足";
            } else if (sunlightHoursDeviation > 10) {
                sunlightFactor = 1.04;
                sunlightImpact = "光照偏多";
            } else if (sunlightHoursDeviation >= -10) {
                sunlightFactor = 1.0;
                sunlightImpact = "适宜";
            } else if (sunlightHoursDeviation > -30) {
                sunlightFactor = 0.95;
                sunlightImpact = "光照偏少";
            } else {
                sunlightFactor = 0.85;
                sunlightImpact = "持续阴雨寡照";
            }
            
            totalFactor *= Math.pow(sunlightFactor, sunlightWeight);
            factorDetail.append(String.format("日照偏差+%.1f%%，影响：%s(权重%.0f%%)；", 
                                 sunlightHoursDeviation, sunlightImpact, sunlightWeight * 100));
        }
        
        if (windSpeedDeviation != null) {
            double windFactor = 1.0;
            String windImpact = "正常";
            
            if (windSpeedDeviation > 50) {
                windFactor = 0.75;
                windImpact = "大风灾害";
            } else if (windSpeedDeviation > 30) {
                windFactor = 0.90;
                windImpact = "风力偏大";
            } else if (windSpeedDeviation >= -10) {
                windFactor = 1.0;
                windImpact = "适宜";
            } else if (windSpeedDeviation > -30) {
                windFactor = 1.0;
                windImpact = "无风";
            } else {
                windFactor = 1.0;
                windImpact = "持续静风";
            }
            
            totalFactor *= Math.pow(windFactor, windWeight);
            factorDetail.append(String.format("风速偏差+%.1f%%，影响：%s(权重%.0f%%)", 
                                 windSpeedDeviation, windImpact, windWeight * 100));
        }
        
        totalFactor = Math.max(0.5, Math.min(1.5, totalFactor));
        
        return new WeatherFactorInfo(
            totalFactor,
            baseFactor,
            tempSensitivity, rainSensitivity, sunlightSensitivity, windSensitivity,
            temperatureDeviation, rainfallDeviation, sunlightHoursDeviation, windSpeedDeviation,
            factorDetail.toString()
        );
    }
    
    private VarietyFactorInfo getVarietyFactor(Long cropId, String varietyName) {
        if (varietyName == null || varietyName.isEmpty()) {
            return new VarietyFactorInfo(1.0, "常规品种", false, null);
        }
        
        Optional<CropVariety> varietyOpt = cropVarietyRepository.findByCropIdAndVarietyName(
            cropId, varietyName
        );
        
        if (varietyOpt.isPresent()) {
            CropVariety variety = varietyOpt.get();
            double factor = variety.getEffectiveYieldFactor();
            return new VarietyFactorInfo(
                factor,
                variety.getVarietyName(),
                true,
                variety.getVarietyType()
            );
        }
        
        return new VarietyFactorInfo(1.0, varietyName, false, null);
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
                                    null, null,
                                    optimistic, normal, conservative);
    }
    
    public static class WeatherFactorInfo {
        private final double totalFactor;
        private final double baseFactor;
        private final double temperatureSensitivity;
        private final double rainfallSensitivity;
        private final double sunlightSensitivity;
        private final double windSpeedSensitivity;
        private final Double temperatureDeviation;
        private final Double rainfallDeviation;
        private final Double sunlightHoursDeviation;
        private final Double windSpeedDeviation;
        private final String factorDetail;
        
        public WeatherFactorInfo(double totalFactor, double baseFactor,
                                  double temperatureSensitivity, double rainfallSensitivity,
                                  double sunlightSensitivity, double windSpeedSensitivity,
                                  Double temperatureDeviation, Double rainfallDeviation,
                                  Double sunlightHoursDeviation, Double windSpeedDeviation,
                                  String factorDetail) {
            this.totalFactor = totalFactor;
            this.baseFactor = baseFactor;
            this.temperatureSensitivity = temperatureSensitivity;
            this.rainfallSensitivity = rainfallSensitivity;
            this.sunlightSensitivity = sunlightSensitivity;
            this.windSpeedSensitivity = windSpeedSensitivity;
            this.temperatureDeviation = temperatureDeviation;
            this.rainfallDeviation = rainfallDeviation;
            this.sunlightHoursDeviation = sunlightHoursDeviation;
            this.windSpeedDeviation = windSpeedDeviation;
            this.factorDetail = factorDetail;
        }
        
        public double getTotalFactor() { return totalFactor; }
        public double getBaseFactor() { return baseFactor; }
        public double getTemperatureSensitivity() { return temperatureSensitivity; }
        public double getRainfallSensitivity() { return rainfallSensitivity; }
        public double getSunlightSensitivity() { return sunlightSensitivity; }
        public double getWindSpeedSensitivity() { return windSpeedSensitivity; }
        public Double getTemperatureDeviation() { return temperatureDeviation; }
        public Double getRainfallDeviation() { return rainfallDeviation; }
        public Double getSunlightHoursDeviation() { return sunlightHoursDeviation; }
        public Double getWindSpeedDeviation() { return windSpeedDeviation; }
        public String getFactorDetail() { return factorDetail; }
    }
    
    public static class VarietyFactorInfo {
        private final double varietyFactor;
        private final String varietyName;
        private final boolean foundInDatabase;
        private final String varietyType;
        
        public VarietyFactorInfo(double varietyFactor, String varietyName,
                                  boolean foundInDatabase, String varietyType) {
            this.varietyFactor = varietyFactor;
            this.varietyName = varietyName;
            this.foundInDatabase = foundInDatabase;
            this.varietyType = varietyType;
        }
        
        public double getVarietyFactor() { return varietyFactor; }
        public String getVarietyName() { return varietyName; }
        public boolean isFoundInDatabase() { return foundInDatabase; }
        public String getVarietyType() { return varietyType; }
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
        private final WeatherFactorInfo weatherFactorInfo;
        private final VarietyFactorInfo varietyFactorInfo;
        private final EstimateScenario optimistic;
        private final EstimateScenario normal;
        private final EstimateScenario conservative;
        private final LocalDate estimateDate;
        
        public YieldEstimation(Crop crop, String variety, double plantingAreaMu,
                                double historicalYield, double marketPrice, double weatherFactor,
                                WeatherFactorInfo weatherFactorInfo,
                                VarietyFactorInfo varietyFactorInfo,
                                EstimateScenario optimistic, EstimateScenario normal,
                                EstimateScenario conservative) {
            this.crop = crop;
            this.variety = variety;
            this.plantingAreaMu = plantingAreaMu;
            this.historicalYield = historicalYield;
            this.marketPrice = marketPrice;
            this.weatherFactor = weatherFactor;
            this.weatherFactorInfo = weatherFactorInfo;
            this.varietyFactorInfo = varietyFactorInfo;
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
        public WeatherFactorInfo getWeatherFactorInfo() { return weatherFactorInfo; }
        public VarietyFactorInfo getVarietyFactorInfo() { return varietyFactorInfo; }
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
