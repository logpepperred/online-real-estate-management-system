package com.realestate.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Property image entity supporting multi-photo galleries per property listing.
 */
@Entity
@Table(name = "property_images")
public class PropertyImage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @NotBlank(message = "Image URL is required")
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(length = 150)
    private String caption;

    @Column(name = "is_primary", nullable = false)
    private boolean isPrimary = false;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    public PropertyImage() {
    }

    public PropertyImage(Property property, String imageUrl, String caption, boolean isPrimary, Integer displayOrder) {
        this.property = property;
        this.imageUrl = imageUrl;
        this.caption = caption;
        this.isPrimary = isPrimary;
        this.displayOrder = displayOrder;
    }

    @PrePersist
    protected void onCreateImage() {
        onCreateBase();
    }

    @Override
    public String getEntitySummary() {
        return "PropertyImage #" + id + " for Property #" + (property != null ? property.getId() : "N/A");
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public boolean isPrimary() {
        return isPrimary;
    }

    public void setPrimary(boolean primary) {
        isPrimary = primary;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
