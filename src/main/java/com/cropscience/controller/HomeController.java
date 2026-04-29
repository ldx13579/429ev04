package com.cropscience.controller;

import com.cropscience.entity.Crop;
import com.cropscience.entity.CropCategory;
import com.cropscience.service.CropCategoryService;
import com.cropscience.service.CropService;
import com.cropscience.service.SearchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class HomeController {
    
    private final CropCategoryService categoryService;
    private final CropService cropService;
    private final SearchHistoryService searchHistoryService;
    
    @GetMapping
    public String home(Model model) {
        List<CropCategory> categories = categoryService.getAllCategories();
        List<Crop> topViewedCrops = cropService.getTopViewedCrops();
        List<Crop> topFavoriteCrops = cropService.getTopFavoriteCrops();
        var popularSearches = searchHistoryService.getPopularSearches();
        
        model.addAttribute("categories", categories);
        model.addAttribute("topViewedCrops", topViewedCrops);
        model.addAttribute("topFavoriteCrops", topFavoriteCrops);
        model.addAttribute("popularSearches", popularSearches);
        
        return "index";
    }
    
    @GetMapping("/category/{id}")
    public String category(@PathVariable Long id, Model model) {
        CropCategory category = categoryService.getCategoryById(id)
                .orElseThrow(() -> new IllegalArgumentException("分类不存在: " + id));
        
        List<Crop> crops = cropService.getCropsByCategory(category);
        List<CropCategory> categories = categoryService.getAllCategories();
        var popularSearches = searchHistoryService.getPopularSearches();
        
        model.addAttribute("category", category);
        model.addAttribute("crops", crops);
        model.addAttribute("categories", categories);
        model.addAttribute("popularSearches", popularSearches);
        
        return "category";
    }
    
    @GetMapping("/crop/{id}")
    public String cropDetail(@PathVariable Long id, Model model) {
        Crop crop = cropService.getCropById(id)
                .orElseThrow(() -> new IllegalArgumentException("作物不存在: " + id));
        
        cropService.incrementViewCount(id);
        
        List<CropCategory> categories = categoryService.getAllCategories();
        var popularSearches = searchHistoryService.getPopularSearches();
        
        model.addAttribute("crop", crop);
        model.addAttribute("categories", categories);
        model.addAttribute("popularSearches", popularSearches);
        model.addAttribute("diseases", crop.getDiseases());
        model.addAttribute("pests", crop.getPests());
        
        return "crop-detail";
    }
}
