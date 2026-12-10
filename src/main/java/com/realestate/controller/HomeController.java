package com.realestate.controller;

import com.realestate.model.Property;
import com.realestate.model.PropertyCategory;
import com.realestate.model.PropertyImage;
import com.realestate.model.PropertyStatus;
import com.realestate.model.Role;
import com.realestate.service.PropertyCategoryService;
import com.realestate.service.PropertyService;
import com.realestate.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.*;

@Controller
public class HomeController {

    private final PropertyService propertyService;
    private final PropertyCategoryService categoryService;
    private final UserService userService;

    public HomeController(PropertyService propertyService,
                          PropertyCategoryService categoryService,
                          UserService userService) {
        this.propertyService = propertyService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping({"/", "/home"})
    public String index(Model model, Authentication auth) {
        List<Property> approvedProperties = propertyService.getApprovedProperties();
        List<PropertyCategory> categories = categoryService.getAllCategories();

        Map<String, Long> categoryCounts = new HashMap<>();
        for (Property p : approvedProperties) {
            String type = p.getPropertyType() != null ? p.getPropertyType() : "Other";
            categoryCounts.put(type, categoryCounts.getOrDefault(type, 0L) + 1L);
        }

        model.addAttribute("featuredProperties", approvedProperties);
        model.addAttribute("categories", categories);
        model.addAttribute("categoryCounts", categoryCounts);
        model.addAttribute("totalProperties", propertyService.countByStatus(PropertyStatus.APPROVED));
        model.addAttribute("totalManagers", userService.countByRole(Role.ROLE_PROPERTY_MANAGER));
        model.addAttribute("totalTenants", userService.countByRole(Role.ROLE_TENANT));

        if (auth != null && auth.isAuthenticated()) {
            userService.findByEmail(auth.getName()).ifPresent(user -> model.addAttribute("currentUser", user));
        }

        return "index";
    }

    @GetMapping("/properties")
    public String browseProperties(@RequestParam(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "propertyType", required = false) String propertyType,
                                   @RequestParam(value = "minPrice", required = false) Double minPrice,
                                   @RequestParam(value = "maxPrice", required = false) Double maxPrice,
                                   @RequestParam(value = "bedrooms", required = false) Integer bedrooms,
                                   Model model, Authentication auth) {

        List<Property> properties = propertyService.searchProperties(keyword, propertyType, minPrice, maxPrice, bedrooms);
        model.addAttribute("properties", properties);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("propertyType", propertyType);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("bedrooms", bedrooms);

        if (auth != null && auth.isAuthenticated()) {
            userService.findByEmail(auth.getName()).ifPresent(user -> model.addAttribute("currentUser", user));
        }

        return "properties";
    }

    @GetMapping("/properties/{id}")
    public String propertyDetails(@PathVariable("id") Long id, Model model, Authentication auth) {
        Optional<Property> opt = propertyService.findById(id);
        if (opt.isEmpty()) {
            return "redirect:/properties";
        }

        Property property = opt.get();
        propertyService.incrementViews(property);

        List<PropertyImage> galleryImages = new ArrayList<>(property.getImages());
        if (galleryImages.isEmpty()) {
            galleryImages.add(new PropertyImage(property, property.getPrimaryImageUrl(), property.getTitle(), true, 1));
        }

        List<Property> similarProperties = propertyService.getApprovedProperties().stream()
                .filter(p -> !p.getId().equals(property.getId()))
                .limit(3)
                .toList();

        model.addAttribute("property", property);
        model.addAttribute("galleryImages", galleryImages);
        model.addAttribute("similarProperties", similarProperties);

        if (auth != null && auth.isAuthenticated()) {
            userService.findByEmail(auth.getName()).ifPresent(user -> model.addAttribute("currentUser", user));
        }

        return "property-detail";
    }
}
