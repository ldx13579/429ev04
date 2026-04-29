package com.cropscience.repository;

import com.cropscience.entity.CropCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CropCategoryRepository extends JpaRepository<CropCategory, Long> {
    List<CropCategory> findAllByOrderBySortOrderAsc();
    Optional<CropCategory> findByName(String name);
}
