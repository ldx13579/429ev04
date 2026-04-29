package com.cropscience.config;

import com.cropscience.entity.*;
import com.cropscience.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final CropCategoryRepository categoryRepository;
    private final CropRepository cropRepository;
    private final DiseaseRepository diseaseRepository;
    private final PestRepository pestRepository;
    
    @Override
    @Transactional
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        
        initCategories();
        initCrops();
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
}
