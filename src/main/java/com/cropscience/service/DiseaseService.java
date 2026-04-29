package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.Disease;
import com.cropscience.repository.DiseaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiseaseService {
    
    private final DiseaseRepository diseaseRepository;
    
    public List<Disease> getAllDiseases() {
        return diseaseRepository.findAll();
    }
    
    public Optional<Disease> getDiseaseById(Long id) {
        return diseaseRepository.findById(id);
    }
    
    public List<Disease> getDiseasesByCrop(Crop crop) {
        return diseaseRepository.findByCropOrderBySeverityLevelDesc(crop);
    }
    
    public List<Disease> searchDiseasesByName(String name) {
        return diseaseRepository.findByNameContaining(name);
    }
    
    @Transactional
    public Disease saveDisease(Disease disease) {
        return diseaseRepository.save(disease);
    }
    
    @Transactional
    public void deleteDisease(Long id) {
        diseaseRepository.deleteById(id);
    }
}
