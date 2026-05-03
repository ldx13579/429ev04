package com.cropscience.config;

import com.cropscience.entity.*;
import com.cropscience.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final CropCategoryRepository categoryRepository;
    private final CropRepository cropRepository;
    private final DiseaseRepository diseaseRepository;
    private final PestRepository pestRepository;
    private final RegionRepository regionRepository;
    private final CropRegionRepository cropRegionRepository;
    private final QuizRepository quizRepository;
    private final BadgeRepository badgeRepository;
    private final WallpaperRepository wallpaperRepository;
    private final QuestionRepository questionRepository;
    
    @Override
    @Transactional
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            initCategories();
        }
        
        if (cropRepository.count() == 0) {
            initCrops();
        }
        
        if (regionRepository.count() == 0) {
            Crop rice = cropRepository.findByName("水稻").orElse(null);
            initRegions(rice);
        }
        
        if (quizRepository.count() == 0) {
            initQuizzes();
        }
        
        if (badgeRepository.count() == 0) {
            initBadges();
        }
        
        if (wallpaperRepository.count() == 0) {
            initWallpapers();
        }
        
        if (questionRepository.count() == 0) {
            initQuestions();
        }
    }
    
    private void initCategories() {
        CropCategory grain = new CropCategory();
        grain.setName("粮食作物");
        grain.setDescription("包括水稻、小麦、玉米、大豆等主要粮食作物");
        grain.setIcon("bi-wheat");
        grain.setSortOrder(1);
        categoryRepository.save(grain);
        
        CropCategory economic = new CropCategory();
        economic.setName("经济作物");
        economic.setDescription("包括棉花、烟草、茶叶等具有经济价值的作物");
        economic.setIcon("bi-cash-stack");
        economic.setSortOrder(2);
        categoryRepository.save(economic);
        
        CropCategory oil = new CropCategory();
        oil.setName("油料作物");
        oil.setDescription("包括花生、油菜、芝麻等用于提取油脂的作物");
        oil.setIcon("bi-droplet");
        oil.setSortOrder(3);
        categoryRepository.save(oil);
        
        CropCategory vegetable = new CropCategory();
        vegetable.setName("蔬菜作物");
        vegetable.setDescription("包括白菜、萝卜、番茄、黄瓜等各类蔬菜");
        vegetable.setIcon("bi-basket");
        vegetable.setSortOrder(4);
        categoryRepository.save(vegetable);
        
        CropCategory fruit = new CropCategory();
        fruit.setName("水果作物");
        fruit.setDescription("包括苹果、香蕉、柑橘、葡萄等各类水果");
        fruit.setIcon("bi-apple");
        fruit.setSortOrder(5);
        categoryRepository.save(fruit);
        
        CropCategory feed = new CropCategory();
        feed.setName("饲料作物");
        feed.setDescription("包括苜蓿、青贮玉米等用于动物饲料的作物");
        feed.setIcon("bi-barn");
        feed.setSortOrder(6);
        categoryRepository.save(feed);
    }
    
    private void initCrops() {
        CropCategory grainCategory = categoryRepository.findByName("粮食作物").orElse(null);
        CropCategory vegetableCategory = categoryRepository.findByName("蔬菜作物").orElse(null);
        CropCategory fruitCategory = categoryRepository.findByName("水果作物").orElse(null);
        CropCategory oilCategory = categoryRepository.findByName("油料作物").orElse(null);
        
        if (grainCategory != null) {
            Crop rice = new Crop();
            rice.setName("水稻");
            rice.setScientificName("Oryza sativa");
            rice.setFamily("禾本科");
            rice.setGenus("稻属");
            rice.setCategory(grainCategory);
            rice.setIntroduction("水稻是一年生禾本科植物，是世界上最主要的粮食作物之一。水稻原产于中国和印度，七千年前中国长江流域的先民们就曾种植水稻。水稻喜高温、多湿、短日照，对土壤要求不严。");
            rice.setGrowthCycle("一年生");
            rice.setGrowthDays(120);
            rice.setMainRegions("中国南方地区、东南亚、印度等亚洲国家");
            rice.setSuitableSeasons("春夏季");
            rice.setUses("食用、酿酒、饲料、工业原料");
            rice.setNutritionalValue("水稻富含碳水化合物、蛋白质、维生素B族等营养成分，是人类能量的主要来源之一。");
            rice.setViewCount(156);
            rice.setFavoriteCount(42);
            cropRepository.save(rice);
            
            Disease riceBlast = new Disease();
            riceBlast.setName("稻瘟病");
            riceBlast.setAlias("稻热病、火烧瘟");
            riceBlast.setCrop(rice);
            riceBlast.setSymptoms("叶片上出现梭形病斑，中央灰白色，边缘褐色，有黄色晕圈。严重时病斑汇合，叶片枯死。穗颈发病时造成白穗。");
            riceBlast.setPathogen("由灰梨孢菌（Pyricularia oryzae）引起，属半知菌亚门真菌。");
            riceBlast.setOccurrencePattern("病菌以菌丝体和分生孢子在病稻草和病谷上越冬。气温在25-28℃、高湿条件下有利于发病。氮肥过多、种植过密、长期深灌会加重发病。");
            riceBlast.setPreventionMethods("1. 选用抗病品种；2. 合理施肥，增施磷钾肥；3. 合理密植，改善田间通风透光条件；4. 及时处理病稻草。");
            riceBlast.setGreenControlMethods("1. 生物防治：使用春雷霉素、井冈霉素等生物农药；2. 加强田间管理，科学灌水；3. 利用稻瘟病拮抗菌进行防治。");
            riceBlast.setFolkRemedies("【土法偏方1】大蒜汁防治：将大蒜捣烂，按1:10比例加水浸泡24小时，过滤后喷洒叶面，每7天喷一次，连喷2-3次。\n【土法偏方2】草木灰撒施：在发病初期，每亩撒施草木灰50-75公斤，可减轻病害发生。\n【土法偏方3】茶枯水灌根：将茶枯饼粉碎，加水浸泡3天，取滤液灌根，可增强植株抗病能力。");
            riceBlast.setFolkRemedySources("南方稻区老农经验、民间种植手册");
            riceBlast.setSeverityLevel(3);
            diseaseRepository.save(riceBlast);
            
            Pest riceBorer = new Pest();
            riceBorer.setName("三化螟");
            riceBorer.setAlias("钻心虫");
            riceBorer.setScientificName("Scirpophaga incertulas");
            riceBorer.setCrop(rice);
            riceBorer.setAppearance("成虫体长约12mm，雄蛾灰黄色，前翅中央有1小黑点；雌蛾黄白色，前翅黄色，外缘有7个小黑点。幼虫黄白色，背中线绿色。");
            riceBorer.setSymptoms("幼虫钻蛀稻茎，造成枯心苗、枯孕穗、白穗等症状。蛀孔处有虫粪。");
            riceBorer.setOccurrencePattern("以老熟幼虫在稻桩内越冬。成虫有趋光性，卵多产在叶片上部。幼虫孵化后从叶鞘蛀入茎内。");
            riceBorer.setPreventionMethods("1. 秋耕冬灌，消灭越冬虫源；2. 调整播种期，避开蚁螟盛孵期；3. 设置诱杀田。");
            riceBorer.setGreenControlMethods("1. 生物防治：释放赤眼蜂，使用苏云金杆菌等；2. 物理防治：灯光诱杀成虫；3. 性诱剂诱杀雄蛾。");
            riceBorer.setFolkRemedies("【土法偏方1】烟秆水防治：将烟草茎秆切碎，加水煮沸30分钟，过滤后加少量洗衣粉喷洒，可杀卵和初孵幼虫。\n【土法偏方2】苦楝叶诱杀：将苦楝树叶切碎，撒入田间，可诱杀成虫。\n【土法偏方3】人工摘卵块：在螟蛾产卵盛期，人工摘除卵块和枯心苗，集中深埋处理。");
            riceBorer.setFolkRemedySources("江浙地区老农经验、传统植保手册");
            riceBorer.setSeverityLevel(3);
            pestRepository.save(riceBorer);
            
            Crop wheat = new Crop();
            wheat.setName("小麦");
            wheat.setScientificName("Triticum aestivum");
            wheat.setFamily("禾本科");
            wheat.setGenus("小麦属");
            wheat.setCategory(grainCategory);
            wheat.setIntroduction("小麦是小麦属植物的统称，是一种在世界各地广泛种植的谷类作物。小麦是三大谷物之一，几乎全作食用，仅约有六分之一作为饲料使用。");
            wheat.setGrowthCycle("一年生或越年生");
            wheat.setGrowthDays(230);
            wheat.setMainRegions("中国北方地区、华北平原、东北平原等");
            wheat.setSuitableSeasons("秋冬季");
            wheat.setUses("食用、饲料、酿酒、工业原料");
            wheat.setNutritionalValue("小麦富含淀粉、蛋白质、脂肪、矿物质、钙、铁、硫胺素、核黄素、烟酸及维生素A等。");
            wheat.setViewCount(132);
            wheat.setFavoriteCount(38);
            cropRepository.save(wheat);
            
            Crop corn = new Crop();
            corn.setName("玉米");
            corn.setScientificName("Zea mays");
            corn.setFamily("禾本科");
            corn.setGenus("玉蜀黍属");
            corn.setCategory(grainCategory);
            corn.setIntroduction("玉米是一年生雌雄同株异花授粉植物， 植株高大， 茎强壮， 是重要的粮食作物和饲料作物， 也是全世界总产量最高的农作物。");
            corn.setGrowthCycle("一年生");
            corn.setGrowthDays(100);
            corn.setMainRegions("中国东北地区、华北地区、西南地区等");
            corn.setSuitableSeasons("春夏季");
            corn.setUses("食用、饲料、工业原料、生物燃料");
            corn.setNutritionalValue("玉米富含维生素E、膳食纤维、黄体素、烟酸等营养成分，具有抗氧化、降低胆固醇等保健作用。");
            corn.setViewCount(118);
            corn.setFavoriteCount(35);
            cropRepository.save(corn);
        }
        
        if (vegetableCategory != null) {
            Crop tomato = new Crop();
            tomato.setName("番茄");
            tomato.setScientificName("Lycopersicon esculentum");
            tomato.setFamily("茄科");
            tomato.setGenus("茄属");
            tomato.setCategory(vegetableCategory);
            tomato.setIntroduction("番茄是茄科茄属一年生或多年生草本植物，体高0.6-2米，全体生粘质腺毛，有强烈气味，茎易倒伏，叶羽状复叶或羽状深裂。");
            tomato.setGrowthCycle("一年生");
            tomato.setGrowthDays(120);
            tomato.setMainRegions("全国各地均有栽培");
            tomato.setSuitableSeasons("春夏季");
            tomato.setUses("食用、加工、观赏");
            tomato.setNutritionalValue("番茄富含维生素C、番茄红素、胡萝卜素等营养成分，具有抗氧化、保护心血管等功效。");
            tomato.setViewCount(98);
            tomato.setFavoriteCount(28);
            cropRepository.save(tomato);
            
            Disease tomatoMosaic = new Disease();
            tomatoMosaic.setName("番茄病毒病");
            tomatoMosaic.setCrop(tomato);
            tomatoMosaic.setSymptoms("叶片出现黄绿相间的花叶症状，叶片皱缩、卷曲，植株矮化，果实畸形、着色不均。");
            tomatoMosaic.setPathogen("由烟草花叶病毒(TMV)、黄瓜花叶病毒(CMV)等多种病毒引起。");
            tomatoMosaic.setOccurrencePattern("病毒在病株残体、种子、杂草上越冬，通过蚜虫、汁液接触传播。高温干旱、蚜虫大发生时病害严重。");
            tomatoMosaic.setPreventionMethods("1. 选用抗病品种；2. 种子消毒处理；3. 及时防治蚜虫；4. 避免与茄科作物连作。");
            tomatoMosaic.setGreenControlMethods("1. 覆盖银灰色地膜驱蚜；2. 设置黄板诱杀蚜虫；3. 喷施弱毒疫苗进行免疫保护。");
            tomatoMosaic.setFolkRemedies("【土法偏方1】牛奶喷洒：将鲜牛奶按1:10比例稀释，在发病初期喷洒叶片，可减轻病毒危害。\n【土法偏方2】辣椒水防治：取红辣椒500克，加水煮沸30分钟，过滤后加少量肥皂水喷洒，可驱杀蚜虫。\n【土法偏方3】高锰酸钾浸种：播种前用0.1%高锰酸钾溶液浸种30分钟，可杀灭种子表面病毒。");
            tomatoMosaic.setFolkRemedySources("菜农经验总结、蔬菜种植论坛");
            tomatoMosaic.setSeverityLevel(2);
            diseaseRepository.save(tomatoMosaic);
            
            Crop cabbage = new Crop();
            cabbage.setName("白菜");
            cabbage.setScientificName("Brassica pekinensis");
            cabbage.setFamily("十字花科");
            cabbage.setGenus("芸薹属");
            cabbage.setCategory(vegetableCategory);
            cabbage.setIntroduction("白菜是十字花科芸苔属一年生或二年生草本植物，原产于中国北方，是中国的传统蔬菜。白菜以柔嫩的叶球、莲座叶或花茎供食用。");
            cabbage.setGrowthCycle("二年生");
            cabbage.setGrowthDays(80);
            cabbage.setMainRegions("全国各地均有栽培，主产区在北方");
            cabbage.setSuitableSeasons("秋冬季");
            cabbage.setUses("食用、腌制");
            cabbage.setNutritionalValue("白菜富含维生素C、膳食纤维、钙等营养成分，热量低，是减肥人士的理想选择。");
            cabbage.setViewCount(86);
            cabbage.setFavoriteCount(22);
            cropRepository.save(cabbage);
        }
        
        if (fruitCategory != null) {
            Crop apple = new Crop();
            apple.setName("苹果");
            apple.setScientificName("Malus domestica");
            apple.setFamily("蔷薇科");
            apple.setGenus("苹果属");
            apple.setCategory(fruitCategory);
            apple.setIntroduction("苹果是蔷薇科苹果亚科苹果属植物，其树为落叶乔木。苹果的果实富含矿物质和维生素，是人们最常食用的水果之一。");
            apple.setGrowthCycle("多年生");
            apple.setGrowthDays(180);
            apple.setMainRegions("中国北方地区、陕西、山东、河南等省");
            apple.setSuitableSeasons("秋季");
            apple.setUses("食用、加工、酿酒");
            apple.setNutritionalValue("苹果富含维生素C、膳食纤维、果胶、抗氧化物质等，具有降低胆固醇、促进消化等功效。");
            apple.setViewCount(145);
            apple.setFavoriteCount(45);
            cropRepository.save(apple);
            
            Disease appleScab = new Disease();
            appleScab.setName("苹果炭疽病");
            appleScab.setCrop(apple);
            appleScab.setSymptoms("果实上出现褐色圆形病斑，逐渐扩大并凹陷，表面产生黑色小粒点，排列成轮纹状。病斑下果肉呈褐色腐烂。");
            appleScab.setPathogen("由胶孢炭疽菌引起，属半知菌亚门真菌。");
            appleScab.setOccurrencePattern("病菌在病果、病枝上越冬。高温高湿有利于发病，果实成熟期发病最重。");
            appleScab.setPreventionMethods("1. 清除病源，冬季剪除病枝；2. 果实套袋保护；3. 合理修剪，改善通风透光条件。");
            appleScab.setGreenControlMethods("1. 使用生物农药如多抗霉素；2. 果园生草，改善生态环境；3. 增施有机肥，增强树势。");
            appleScab.setFolkRemedies("【土法偏方1】大蒜泥涂抹：将大蒜捣成泥状，加少量水稀释，用棉签涂抹病斑，可抑制病菌扩散。\n【土法偏方2】食醋喷洒：将食醋按1:5比例稀释，在发病初期喷洒果实，可减轻病害。\n【土法偏方3】生石灰水刷干：冬季用生石灰水涂刷树干，可消灭越冬病菌。");
            appleScab.setFolkRemedySources("果农经验、果树种植传统方法");
            appleScab.setSeverityLevel(2);
            diseaseRepository.save(appleScab);
            
            Crop orange = new Crop();
            orange.setName("柑橘");
            orange.setScientificName("Citrus reticulata");
            orange.setFamily("芸香科");
            orange.setGenus("柑橘属");
            orange.setCategory(fruitCategory);
            orange.setIntroduction("柑橘是芸香科柑橘属植物，性喜温暖湿润气候，耐寒性较柚、酸橙、甜橙稍强。中国是柑橘的重要原产地之一。");
            orange.setGrowthCycle("多年生");
            orange.setGrowthDays(200);
            orange.setMainRegions("中国南方地区、广东、广西、福建、四川等省");
            orange.setSuitableSeasons("秋冬季");
            orange.setUses("食用、加工、药用");
            orange.setNutritionalValue("柑橘富含维生素C、柠檬酸、膳食纤维、类黄酮等营养成分，具有抗氧化、增强免疫力等功效。");
            orange.setViewCount(125);
            orange.setFavoriteCount(38);
            cropRepository.save(orange);
        }
        
        if (oilCategory != null) {
            Crop peanut = new Crop();
            peanut.setName("花生");
            peanut.setScientificName("Arachis hypogaea");
            peanut.setFamily("豆科");
            peanut.setGenus("落花生属");
            peanut.setCategory(oilCategory);
            peanut.setIntroduction("花生是豆科落花生属一年生草本植物，是我国产量丰富、食用广泛的一种坚果。花生的果实为荚果，果壳的颜色多为黄白色。");
            peanut.setGrowthCycle("一年生");
            peanut.setGrowthDays(130);
            peanut.setMainRegions("中国华北地区、华东地区、东北地区等");
            peanut.setSuitableSeasons("春夏季");
            peanut.setUses("食用、榨油、饲料");
            peanut.setNutritionalValue("花生富含蛋白质、脂肪、维生素E、叶酸等营养成分，具有补脑益智、抗衰老等功效。");
            peanut.setViewCount(102);
            peanut.setFavoriteCount(30);
            cropRepository.save(peanut);
        }
    }
    
    private void initRegions(Crop rice) {
        Region tropical = new Region();
        tropical.setName("热带季风区");
        tropical.setCode("TROPICAL");
        tropical.setType(Region.RegionType.CLIMATE_ZONE);
        tropical.setClimateZone("热带");
        tropical.setAverageTemperature("年平均22-26℃");
        tropical.setAnnualRainfall("1500-2000mm");
        tropical.setSoilType("砖红壤、赤红壤");
        tropical.setDescription("全年高温多雨，适合种植热带经济作物");
        tropical.setSortOrder(1);
        regionRepository.save(tropical);
        
        Region subtropical = new Region();
        subtropical.setName("亚热带季风区");
        subtropical.setCode("SUBTROPICAL");
        subtropical.setType(Region.RegionType.CLIMATE_ZONE);
        subtropical.setClimateZone("亚热带");
        subtropical.setAverageTemperature("年平均15-22℃");
        subtropical.setAnnualRainfall("1000-1500mm");
        subtropical.setSoilType("红壤、黄壤");
        subtropical.setDescription("四季分明，雨热同期，适合种植水稻、油菜等作物");
        subtropical.setSortOrder(2);
        regionRepository.save(subtropical);
        
        Region temperate = new Region();
        temperate.setName("温带季风区");
        temperate.setCode("TEMPERATE");
        temperate.setType(Region.RegionType.CLIMATE_ZONE);
        temperate.setClimateZone("温带");
        temperate.setAverageTemperature("年平均8-15℃");
        temperate.setAnnualRainfall("500-1000mm");
        temperate.setSoilType("褐土、棕壤");
        temperate.setDescription("夏季高温多雨，冬季寒冷干燥，适合种植小麦、玉米等作物");
        temperate.setSortOrder(3);
        regionRepository.save(temperate);
        
        if (rice != null) {
            CropRegion cr1 = new CropRegion();
            cr1.setCrop(rice);
            cr1.setRegion(subtropical);
            cr1.setSuitability(CropRegion.SuitabilityLevel.HIGHLY_RECOMMENDED);
            cr1.setRecommendedVarieties("籼稻、粳稻、杂交稻");
            cr1.setSowingPeriod("早稻：3-4月，晚稻：7-8月");
            cr1.setHarvestPeriod("早稻：7月，晚稻：11月");
            cr1.setSowingMonths("3-4, 7-8");
            cr1.setHistoricalYield(550.0);
            cr1.setMarketPrice(2.8);
            cr1.setWeatherFactorBase(1.0);
            cr1.setYieldOptimisticFactor(1.2);
            cr1.setYieldConservativeFactor(0.85);
            cr1.setCultivationNotes("选择排灌方便的稻田，合理密植，科学施肥");
            cr1.setClimateNotes("亚热带气候温暖湿润，非常适合水稻生长，注意雨季排水");
            cr1.setSoilNotes("红壤、黄壤pH值偏低，可适当施用石灰改良");
            cr1.setPestDiseaseNotes("注意防治稻瘟病、纹枯病、三化螟等");
            cr1.setPrecautions("关注天气预报，避免高温干旱或暴雨洪涝影响");
            cropRegionRepository.save(cr1);
            
            CropRegion cr2 = new CropRegion();
            cr2.setCrop(rice);
            cr2.setRegion(tropical);
            cr2.setSuitability(CropRegion.SuitabilityLevel.RECOMMENDED);
            cr2.setRecommendedVarieties("热带籼稻、糯稻");
            cr2.setSowingPeriod("全年可种，主要雨季开始时");
            cr2.setHarvestPeriod("播种后100-120天");
            cr2.setSowingMonths("1-12");
            cr2.setHistoricalYield(600.0);
            cr2.setMarketPrice(2.6);
            cr2.setWeatherFactorBase(0.95);
            cr2.setYieldOptimisticFactor(1.15);
            cr2.setYieldConservativeFactor(0.8);
            cr2.setCultivationNotes("可一年三熟，注意轮作换茬");
            cr2.setClimateNotes("高温多雨，病虫害风险较高，加强监测");
            cr2.setSoilNotes("砖红壤肥力较高，但注意保水保肥");
            cr2.setPestDiseaseNotes("热带地区病虫害发生频繁，注意综合防治");
            cr2.setPrecautions("注意台风季影响，选择抗倒伏品种");
            cropRegionRepository.save(cr2);
        }
    }
    
    private void initQuizzes() {
        Quiz q1 = new Quiz();
        q1.setType(Quiz.QuizType.KNOWLEDGE_QUESTION);
        q1.setDifficulty(Quiz.QuizDifficulty.EASY);
        q1.setQuestion("水稻属于哪一科的植物？");
        q1.setCorrectOptionIndex(0);
        q1.setExplanation("水稻（Oryza sativa）属于禾本科稻属，是重要的粮食作物之一。");
        q1.setPoints(10);
        
        List<QuizOption> options1 = new ArrayList<>();
        
        QuizOption o1_1 = new QuizOption();
        o1_1.setQuiz(q1);
        o1_1.setContent("禾本科");
        o1_1.setSortOrder(0);
        options1.add(o1_1);
        
        QuizOption o1_2 = new QuizOption();
        o1_2.setQuiz(q1);
        o1_2.setContent("豆科");
        o1_2.setSortOrder(1);
        options1.add(o1_2);
        
        QuizOption o1_3 = new QuizOption();
        o1_3.setQuiz(q1);
        o1_3.setContent("十字花科");
        o1_3.setSortOrder(2);
        options1.add(o1_3);
        
        QuizOption o1_4 = new QuizOption();
        o1_4.setQuiz(q1);
        o1_4.setContent("茄科");
        o1_4.setSortOrder(3);
        options1.add(o1_4);
        
        q1.setOptions(options1);
        quizRepository.save(q1);
        
        Quiz q2 = new Quiz();
        q2.setType(Quiz.QuizType.KNOWLEDGE_QUESTION);
        q2.setDifficulty(Quiz.QuizDifficulty.MEDIUM);
        q2.setQuestion("以下哪种作物的主要食用部分是果实？");
        q2.setCorrectOptionIndex(1);
        q2.setExplanation("番茄的主要食用部分是果实，而小麦、水稻、白菜的主要食用部分分别是种子、种子、叶球。");
        q2.setPoints(15);
        
        List<QuizOption> options2 = new ArrayList<>();
        
        QuizOption o2_1 = new QuizOption();
        o2_1.setQuiz(q2);
        o2_1.setContent("小麦");
        o2_1.setSortOrder(0);
        options2.add(o2_1);
        
        QuizOption o2_2 = new QuizOption();
        o2_2.setQuiz(q2);
        o2_2.setContent("番茄");
        o2_2.setSortOrder(1);
        options2.add(o2_2);
        
        QuizOption o2_3 = new QuizOption();
        o2_3.setQuiz(q2);
        o2_3.setContent("水稻");
        o2_3.setSortOrder(2);
        options2.add(o2_3);
        
        QuizOption o2_4 = new QuizOption();
        o2_4.setQuiz(q2);
        o2_4.setContent("白菜");
        o2_4.setSortOrder(3);
        options2.add(o2_4);
        
        q2.setOptions(options2);
        quizRepository.save(q2);
        
        Quiz q3 = new Quiz();
        q3.setType(Quiz.QuizType.KNOWLEDGE_QUESTION);
        q3.setDifficulty(Quiz.QuizDifficulty.HARD);
        q3.setQuestion("苹果炭疽病的病原是什么？");
        q3.setCorrectOptionIndex(2);
        q3.setExplanation("苹果炭疽病由胶孢炭疽菌引起，属于半知菌亚门真菌。主要危害果实，形成圆形凹陷病斑。");
        q3.setPoints(20);
        
        List<QuizOption> options3 = new ArrayList<>();
        
        QuizOption o3_1 = new QuizOption();
        o3_1.setQuiz(q3);
        o3_1.setContent("灰梨孢菌");
        o3_1.setSortOrder(0);
        options3.add(o3_1);
        
        QuizOption o3_2 = new QuizOption();
        o3_2.setQuiz(q3);
        o3_2.setContent("烟草花叶病毒");
        o3_2.setSortOrder(1);
        options3.add(o3_2);
        
        QuizOption o3_3 = new QuizOption();
        o3_3.setQuiz(q3);
        o3_3.setContent("胶孢炭疽菌");
        o3_3.setSortOrder(2);
        options3.add(o3_3);
        
        QuizOption o3_4 = new QuizOption();
        o3_4.setQuiz(q3);
        o3_4.setContent("赤霉菌");
        o3_4.setSortOrder(3);
        options3.add(o3_4);
        
        q3.setOptions(options3);
        quizRepository.save(q3);
    }
    
    private void initBadges() {
        Badge b1 = new Badge();
        b1.setCode("NEWBIE");
        b1.setName("新手探索者");
        b1.setDescription("完成第一道题目即可获得");
        b1.setIcon("bi-star");
        b1.setRarity(Badge.BadgeRarity.COMMON);
        b1.setRequiredQuizzes(1);
        b1.setSortOrder(1);
        badgeRepository.save(b1);
        
        Badge b2 = new Badge();
        b2.setCode("LEARNER");
        b2.setName("求知达人");
        b2.setDescription("完成10道题目即可获得");
        b2.setIcon("bi-book");
        b2.setRarity(Badge.BadgeRarity.UNCOMMON);
        b2.setRequiredQuizzes(10);
        b2.setSortOrder(2);
        badgeRepository.save(b2);
        
        Badge b3 = new Badge();
        b3.setCode("EXPERT");
        b3.setName("作物专家");
        b3.setDescription("累计获得500积分即可获得");
        b3.setIcon("bi-trophy");
        b3.setRarity(Badge.BadgeRarity.RARE);
        b3.setRequiredScore(500);
        b3.setSortOrder(3);
        badgeRepository.save(b3);
        
        Badge b4 = new Badge();
        b4.setCode("STREAK");
        b4.setName("连胜达人");
        b4.setDescription("连续答对5道题目即可获得");
        b4.setIcon("bi-fire");
        b4.setRarity(Badge.BadgeRarity.EPIC);
        b4.setRequiredCorrectStreak(5);
        b4.setSortOrder(4);
        badgeRepository.save(b4);
        
        Badge b5 = new Badge();
        b5.setCode("MASTER");
        b5.setName("作物大师");
        b5.setDescription("累计获得2000积分即可获得");
        b5.setIcon("bi-crown");
        b5.setRarity(Badge.BadgeRarity.LEGENDARY);
        b5.setRequiredScore(2000);
        b5.setSortOrder(5);
        badgeRepository.save(b5);
    }
    
    private void initWallpapers() {
        Wallpaper w1 = new Wallpaper();
        w1.setCode("RICE_FIELD");
        w1.setName("金色稻田");
        w1.setDescription("阳光下的稻田，金黄的稻穗随风摇曳");
        w1.setImageUrl("https://picsum.photos/1920/1080?random=101");
        w1.setThumbnailUrl("https://picsum.photos/300/200?random=101");
        w1.setResolution("1920x1080");
        w1.setCategory(Wallpaper.WallpaperCategory.CROP);
        w1.setRequiredScore(50);
        w1.setSortOrder(1);
        wallpaperRepository.save(w1);
        
        Wallpaper w2 = new Wallpaper();
        w2.setCode("WHEAT_FIELD");
        w2.setName("麦浪起伏");
        w2.setDescription("风吹麦浪，丰收的喜悦");
        w2.setImageUrl("https://picsum.photos/1920/1080?random=102");
        w2.setThumbnailUrl("https://picsum.photos/300/200?random=102");
        w2.setResolution("1920x1080");
        w2.setCategory(Wallpaper.WallpaperCategory.CROP);
        w2.setRequiredScore(100);
        w2.setSortOrder(2);
        wallpaperRepository.save(w2);
        
        Wallpaper w3 = new Wallpaper();
        w3.setCode("ORCHARD");
        w3.setName("硕果累累");
        w3.setDescription("果园里挂满果实的丰收景象");
        w3.setImageUrl("https://picsum.photos/1920/1080?random=103");
        w3.setThumbnailUrl("https://picsum.photos/300/200?random=103");
        w3.setResolution("1920x1080");
        w3.setCategory(Wallpaper.WallpaperCategory.FLOWER);
        w3.setRequiredScore(200);
        w3.setSortOrder(3);
        wallpaperRepository.save(w3);
        
        Wallpaper w4 = new Wallpaper();
        w4.setCode("SUNRISE");
        w4.setName("日出田野");
        w4.setDescription("晨曦中的田园风光");
        w4.setImageUrl("https://picsum.photos/1920/1080?random=104");
        w4.setThumbnailUrl("https://picsum.photos/300/200?random=104");
        w4.setResolution("1920x1080");
        w4.setCategory(Wallpaper.WallpaperCategory.LANDSCAPE);
        w4.setRequiredScore(300);
        w4.setSortOrder(4);
        wallpaperRepository.save(w4);
        
        Wallpaper w5 = new Wallpaper();
        w5.setCode("GARDEN");
        w5.setName("蔬菜园");
        w5.setDescription("生机勃勃的蔬菜种植园");
        w5.setImageUrl("https://picsum.photos/1920/1080?random=105");
        w5.setThumbnailUrl("https://picsum.photos/300/200?random=105");
        w5.setResolution("1920x1080");
        w5.setCategory(Wallpaper.WallpaperCategory.NATURE);
        w5.setRequiredScore(500);
        w5.setSortOrder(5);
        wallpaperRepository.save(w5);
    }
    
    private void initQuestions() {
        Question q1 = new Question();
        q1.setTitle("水稻叶片发黄是什么原因？");
        q1.setContent("我种植的水稻最近叶片开始发黄，从叶尖开始逐渐蔓延到整片叶。请问可能是什么原因导致的？有什么防治方法吗？");
        q1.setUserId("user_001");
        q1.setUserName("种植新手");
        q1.setType(Question.QuestionType.DISEASE_DIAGNOSIS);
        q1.setViewCount(156);
        q1.setLikeCount(23);
        q1.setAnswerCount(2);
        q1.setIsResolved(true);
        questionRepository.save(q1);
        
        Question q2 = new Question();
        q2.setTitle("如何鉴别水稻品种？");
        q2.setContent("我在市场上看到多种水稻种子，如何通过外观鉴别不同的水稻品种？比如籼稻和粳稻有什么区别？");
        q2.setUserId("user_002");
        q2.setUserName("种子选购者");
        q2.setType(Question.QuestionType.VARIETY_IDENTIFICATION);
        q2.setViewCount(89);
        q2.setLikeCount(12);
        q2.setAnswerCount(1);
        q2.setIsResolved(false);
        questionRepository.save(q2);
        
        Question q3 = new Question();
        q3.setTitle("番茄如何整枝打杈？");
        q3.setContent("我种植的番茄长势很旺，侧枝很多。请问如何进行整枝打杈才能提高产量？单干整枝和双干整枝有什么区别？");
        q3.setUserId("user_003");
        q3.setUserName("番茄种植户");
        q3.setType(Question.QuestionType.PLANTING_ISSUE);
        q3.setViewCount(234);
        q3.setLikeCount(45);
        q3.setAnswerCount(3);
        q3.setIsResolved(true);
        questionRepository.save(q3);
    }
}
