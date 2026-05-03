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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {
    
    private final CropService cropService;
    private final CropCategoryService categoryService;
    private final SearchHistoryService searchHistoryService;
    
    @GetMapping
    public String search(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String category,
                        @RequestParam(required = false) String season,
                        @RequestParam(required = false) String use,
                        Model model) {
        
        List<CropCategory> categories = categoryService.getAllCategories();
        var popularSearches = searchHistoryService.getPopularSearches();
        
        model.addAttribute("categories", categories);
        model.addAttribute("popularSearches", popularSearches);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedSeason", season);
        model.addAttribute("selectedUse", use);
        
        List<Crop> results = null;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            searchHistoryService.recordSearch(keyword, "anonymous");
            results = cropService.searchCrops(keyword);
        } else if (season != null && !season.isEmpty()) {
            results = cropService.getCropsBySeason(season);
        }
        
        model.addAttribute("results", results);
        model.addAttribute("resultCount", results != null ? results.size() : 0);
        
        return "search";
    }
    
    @GetMapping("/advanced")
    public String advancedSearch(@RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) String family,
                                  @RequestParam(required = false) String genus,
                                  @RequestParam(required = false) String season,
                                  @RequestParam(required = false) String use,
                                  Model model) {
        
        List<CropCategory> categories = categoryService.getAllCategories();
        var popularSearches = searchHistoryService.getPopularSearches();
        
        model.addAttribute("categories", categories);
        model.addAttribute("popularSearches", popularSearches);
        
        List<Crop> results = null;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            results = cropService.searchCropsAdvanced(keyword);
        }
        
        model.addAttribute("results", results);
        model.addAttribute("keyword", keyword);
        model.addAttribute("family", family);
        model.addAttribute("genus", genus);
        model.addAttribute("season", season);
        model.addAttribute("use", use);
        model.addAttribute("resultCount", results != null ? results.size() : 0);
        
        return "search-advanced";
    }
}
