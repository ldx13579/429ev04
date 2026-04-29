package com.cropscience.controller;

import com.cropscience.entity.CropRegion;
import com.cropscience.entity.Region;
import com.cropscience.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/region")
@RequiredArgsConstructor
public class RegionController {
    
    private final RegionService regionService;
    
    @GetMapping
    public String regionSelection(Model model) {
        List<Region> provinces = regionService.getAllProvinces();
        List<Region> climateZones = regionService.getAllClimateZones();
        
        model.addAttribute("provinces", provinces);
        model.addAttribute("climateZones", climateZones);
        
        return "region/selection";
    }
    
    @GetMapping("/{id}")
    public String regionDetail(@PathVariable Long id, Model model) {
        Optional<Region> regionOpt = regionService.getRegionById(id);
        if (regionOpt.isEmpty()) {
            return "redirect:/region";
        }
        
        Region region = regionOpt.get();
        List<CropRegion> suitableCrops = regionService.getSuitableCropsByRegion(id);
        List<CropRegion> allCrops = regionService.getAllCropsByRegionOrdered(id);
        
        List<Region> provinces = regionService.getAllProvinces();
        List<Region> climateZones = regionService.getAllClimateZones();
        
        model.addAttribute("region", region);
        model.addAttribute("suitableCrops", suitableCrops);
        model.addAttribute("allCrops", allCrops);
        model.addAttribute("provinces", provinces);
        model.addAttribute("climateZones", climateZones);
        model.addAttribute("regionService", regionService);
        
        return "region/detail";
    }
    
    @GetMapping("/climate/{zone}")
    public String climateZoneDetail(@PathVariable String zone, Model model) {
        List<Region> climateZones = regionService.getAllClimateZones();
        Optional<Region> zoneOpt = climateZones.stream()
                .filter(z -> z.getName().contains(zone) || z.getCode() != null && z.getCode().equalsIgnoreCase(zone))
                .findFirst();
        
        if (zoneOpt.isPresent()) {
            return "redirect:/region/" + zoneOpt.get().getId();
        }
        
        List<Region> provinces = regionService.getAllProvinces();
        model.addAttribute("provinces", provinces);
        model.addAttribute("climateZones", climateZones);
        
        return "region/selection";
    }
    
    @GetMapping("/province/{name}")
    public String provinceDetail(@PathVariable String name, Model model) {
        List<Region> provinces = regionService.getAllProvinces();
        Optional<Region> provinceOpt = provinces.stream()
                .filter(p -> p.getName().equals(name) || p.getName().contains(name))
                .findFirst();
        
        if (provinceOpt.isPresent()) {
            return "redirect:/region/" + provinceOpt.get().getId();
        }
        
        List<Region> climateZones = regionService.getAllClimateZones();
        model.addAttribute("provinces", provinces);
        model.addAttribute("climateZones", climateZones);
        
        return "region/selection";
    }
}
