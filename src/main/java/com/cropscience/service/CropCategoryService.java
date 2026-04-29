package com.cropscience.service;

import com.cropscience.entity.CropCategory;
import com.cropscience.repository.CropCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CropCategoryService {
    
    private final CropCategoryRepository categoryRepository;
    
    public List<CropCategory> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }
    
    public Optional<CropCategory> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }
    
    public Optional<CropCategory> getCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }
    
    @Transactional
    public CropCategory saveCategory(CropCategory category) {
        return categoryRepository.save(category);
    }
    
    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
}
