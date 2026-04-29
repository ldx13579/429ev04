package com.cropscience.service;

import com.cropscience.entity.Crop;
import com.cropscience.entity.Pest;
import com.cropscience.repository.PestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PestService {
    
    private final PestRepository pestRepository;
    
    public List<Pest> getAllPests() {
        return pestRepository.findAll();
    }
    
    public Optional<Pest> getPestById(Long id) {
        return pestRepository.findById(id);
    }
    
    public List<Pest> getPestsByCrop(Crop crop) {
        return pestRepository.findByCropOrderBySeverityLevelDesc(crop);
    }
    
    public List<Pest> searchPestsByName(String name) {
        return pestRepository.findByNameContaining(name);
    }
    
    @Transactional
    public Pest savePest(Pest pest) {
        return pestRepository.save(pest);
    }
    
    @Transactional
    public void deletePest(Long id) {
        pestRepository.deleteById(id);
    }
}
