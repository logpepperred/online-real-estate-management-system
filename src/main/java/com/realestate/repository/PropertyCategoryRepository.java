package com.realestate.repository;

import com.realestate.model.PropertyCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PropertyCategoryRepository extends JpaRepository<PropertyCategory, Long> {
    Optional<PropertyCategory> findByNameIgnoreCase(String name);
    Optional<PropertyCategory> findBySlugIgnoreCase(String slug);
}
