package com.realestate.service;

import com.realestate.model.PropertyCategory;
import com.realestate.repository.PropertyCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PropertyCategoryService {

    private final PropertyCategoryRepository categoryRepository;

    public PropertyCategoryService(PropertyCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<PropertyCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<PropertyCategory> findByName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        return categoryRepository.findByNameIgnoreCase(name.trim());
    }

    public Optional<PropertyCategory> findBySlug(String slug) {
        if (slug == null || slug.isBlank()) {
            return Optional.empty();
        }
        return categoryRepository.findBySlugIgnoreCase(slug.trim());
    }
}
