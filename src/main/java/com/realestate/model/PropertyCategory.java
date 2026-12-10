package com.realestate.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Normalized property category entity (Apartment, Villa, Condo, Studio, Townhouse, etc.).
 */
@Entity
@Table(name = "property_categories")
public class PropertyCategory extends BaseEntity {

    @NotBlank(message = "Category name is required")
    @Column(nullable = false, unique = true, length = 60)
    private String name;

    @NotBlank(message = "Category slug is required")
    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    @Column(length = 255)
    private String description;

    @Column(name = "icon_class", length = 60)
    private String iconClass = "bi-building";

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    public PropertyCategory() {
    }

    public PropertyCategory(String name, String slug, String description, String iconClass, String imageUrl) {
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.iconClass = iconClass;
        this.imageUrl = imageUrl;
    }

    @PrePersist
    protected void onCreateCategory() {
        onCreateBase();
    }

    @Override
    public String getEntitySummary() {
        return "Category #" + id + ": " + name + " (" + slug + ")";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconClass() {
        return iconClass;
    }

    public void setIconClass(String iconClass) {
        this.iconClass = iconClass;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
