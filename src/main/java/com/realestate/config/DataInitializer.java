package com.realestate.config;

import com.realestate.model.*;
import com.realestate.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PropertyCategoryRepository categoryRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;
    private final RentalApplicationRepository applicationRepository;
    private final RentalAgreementRepository agreementRepository;
    private final MessageRepository messageRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final ActivityLogRepository activityLogRepository;
    private final NotificationRepository notificationRepository;
    private final PropertyInquiryRepository inquiryRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PropertyCategoryRepository categoryRepository,
                           PropertyRepository propertyRepository,
                           PropertyImageRepository propertyImageRepository,
                           RentalApplicationRepository applicationRepository,
                           RentalAgreementRepository agreementRepository,
                           MessageRepository messageRepository,
                           SystemSettingRepository systemSettingRepository,
                           ActivityLogRepository activityLogRepository,
                           NotificationRepository notificationRepository,
                           PropertyInquiryRepository inquiryRepository,
                           AppointmentRepository appointmentRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.propertyRepository = propertyRepository;
        this.propertyImageRepository = propertyImageRepository;
        this.applicationRepository = applicationRepository;
        this.agreementRepository = agreementRepository;
        this.messageRepository = messageRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.activityLogRepository = activityLogRepository;
        this.notificationRepository = notificationRepository;
        this.inquiryRepository = inquiryRepository;
        this.appointmentRepository = appointmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Ensure property categories always exist even on upgraded databases
        if (categoryRepository.count() == 0) {
            seedCategories();
        }

        if (userRepository.count() > 0) {
            backfillCategoriesAndImages();
            return;
        }

        System.out.println(">>> Initializing sample data for Online Real Estate Management System...");

        // 1. Create Users
        User admin = new User("System Administrator", "admin@realestate.com",
                passwordEncoder.encode("admin123"), Role.ROLE_ADMIN, "+1 (555) 100-2000");

        User manager1 = new User("Sarah Jenkins", "manager@realestate.com",
                passwordEncoder.encode("manager123"), Role.ROLE_PROPERTY_MANAGER, "+1 (555) 234-5678");
        manager1.setBio("Licensed Property Manager with 8+ years managing luxury residences and downtown lofts.");

        User manager2 = new User("David Miller", "david@realestate.com",
                passwordEncoder.encode("manager123"), Role.ROLE_PROPERTY_MANAGER, "+1 (555) 345-6789");
        manager2.setBio("Senior Real Estate Advisor specializing in waterfront condos, villas, and urban studios.");

        User tenant1 = new User("Alex Johnson", "tenant@realestate.com",
                passwordEncoder.encode("tenant123"), Role.ROLE_TENANT, "+1 (555) 987-6543");
        tenant1.setBio("Software Engineer working remotely. Quiet, non-smoker, reliable rent payer.");
        tenant1.setRentalHistoryNotes("Rented 2-bedroom in Austin for 2 years (2022-2024). Perfect on-time payment record.");

        User tenant2 = new User("Emily Davis", "emily@realestate.com",
                passwordEncoder.encode("tenant123"), Role.ROLE_TENANT, "+1 (555) 876-5432");
        tenant2.setBio("Postgraduate medical researcher looking for a tranquil 1BHK/studio apartment.");

        userRepository.saveAll(Arrays.asList(admin, manager1, manager2, tenant1, tenant2));

        // 2. System Settings
        List<SystemSetting> settings = Arrays.asList(
                new SystemSetting("site_name", "EstateHub Real Estate", "Name of the web application", "GENERAL"),
                new SystemSetting("currency_symbol", "$", "Currency symbol for rents and deposits", "FINANCIAL"),
                new SystemSetting("contact_email", "support@estatehub.com", "System support email address", "GENERAL"),
                new SystemSetting("service_fee_percent", "5.0", "Service fee percentage for managers", "FINANCIAL"),
                new SystemSetting("max_upload_size_mb", "10", "Maximum photo upload size in Megabytes", "SYSTEM"),
                new SystemSetting("maintenance_mode", "false", "Whether the system is in maintenance mode", "SYSTEM")
        );
        systemSettingRepository.saveAll(settings);

        PropertyCategory apartmentCat = categoryRepository.findByNameIgnoreCase("Apartment").orElse(null);
        PropertyCategory villaCat = categoryRepository.findByNameIgnoreCase("Villa").orElse(null);
        PropertyCategory studioCat = categoryRepository.findByNameIgnoreCase("Studio").orElse(null);
        PropertyCategory condoCat = categoryRepository.findByNameIgnoreCase("Condo").orElse(null);
        PropertyCategory townhouseCat = categoryRepository.findByNameIgnoreCase("Townhouse").orElse(null);

        // 3. Properties + Multi-Image Galleries
        Property p1 = createPropertyWithGallery(
                "Luxury Downtown Loft with Skyline Views",
                "Stunning contemporary loft located in the heart of downtown. Features 12ft high ceilings, floor-to-ceiling panoramic windows, exposed brick, chef kitchen with stainless steel appliances, and in-unit washer/dryer.",
                "450 Market Street, Apt 14B", "San Francisco", "CA", "94105",
                2800.0, 2800.0, 2, 2, 1150.0, "Apartment", apartmentCat,
                "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=1000&q=80",
                PropertyStatus.APPROVED, manager1, 142, true
        );

        Property p2 = createPropertyWithGallery(
                "Modern Sunset Villa with Private Garden",
                "Spacious suburban villa offering tranquility and modern comfort. Includes private fenced backyard, heated swimming pool, 2-car garage, solar panels, and hardwood floors throughout.",
                "782 Meadowlark Lane", "Austin", "TX", "78704",
                3500.0, 3500.0, 4, 3, 2600.0, "Villa", villaCat,
                "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600566753376-12c8ab7fb75b?auto=format&fit=crop&w=1000&q=80",
                PropertyStatus.APPROVED, manager1, 210, true
        );

        Property p3 = createPropertyWithGallery(
                "Chic Minimalist Studio near Tech Campus",
                "Bright and airy open-concept studio perfect for students or working professionals. Comes fully furnished with high-speed fiber internet connection, modern kitchenette, and secure keycard entry.",
                "120 Innovation Way, Unit 302", "Seattle", "WA", "98109",
                1350.0, 1350.0, 1, 1, 550.0, "Studio", studioCat,
                "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1560185007-cde436f6a4d0?auto=format&fit=crop&w=1000&q=80",
                PropertyStatus.APPROVED, manager2, 89, true
        );

        Property p4 = createPropertyWithGallery(
                "Sunlit Waterfront Condo with Balcony",
                "Direct oceanfront views from your private 8th-floor balcony. Includes central AC, building gym, concierge service, assigned covered parking, and direct beach access.",
                "2200 Ocean Boulevard, Suite 8A", "Miami", "FL", "33139",
                2950.0, 2950.0, 2, 2, 1280.0, "Condo", condoCat,
                "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600585154526-990dced4db0d?auto=format&fit=crop&w=1000&q=80",
                PropertyStatus.APPROVED, manager2, 320, true
        );

        Property p5 = createPropertyWithGallery(
                "Newly Renovated Townhouse with Rooftop Deck",
                "3-story townhouse newly remodeled with marble countertops, smart thermostat, rooftop deck for entertaining, and finished basement ideal for home office or media room.",
                "514 Elm Street", "Chicago", "IL", "60614",
                2400.0, 2400.0, 3, 2, 1800.0, "Townhouse", townhouseCat,
                "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600573472591-ee6b68d14c68?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?auto=format&fit=crop&w=1000&q=80",
                PropertyStatus.PENDING_APPROVAL, manager1, 15, false
        );

        Property p6 = createPropertyWithGallery(
                "Executive High-Rise Penthouse",
                "Exclusive top-floor residence with wrap-around balcony, private elevator access, marble bathrooms, and 24/7 doorman service. Currently under active lease.",
                "100 Central Park West, Penthouse 2", "New York", "NY", "10023",
                4900.0, 4900.0, 3, 3, 2200.0, "Apartment", apartmentCat,
                "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600566753190-17f0baa2a6c3?auto=format&fit=crop&w=1000&q=80",
                "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1000&q=80",
                PropertyStatus.RENTED, manager2, 450, true
        );

        propertyRepository.saveAll(Arrays.asList(p1, p2, p3, p4, p5, p6));

        // 4. Sample Rental Applications
        RentalApplication app1 = new RentalApplication();
        app1.setProperty(p1);
        app1.setTenant(tenant1);
        app1.setStatus(ApplicationStatus.APPROVED);
        app1.setMoveInDate(LocalDate.now().plusWeeks(2));
        app1.setMonthlyIncome(8500.0);
        app1.setOccupation("Senior Software Engineer");
        app1.setNotes("Looking for a 12-month lease. Excellent credit score (780).");
        applicationRepository.save(app1);

        RentalApplication app2 = new RentalApplication();
        app2.setProperty(p3);
        app2.setTenant(tenant2);
        app2.setStatus(ApplicationStatus.PENDING);
        app2.setMoveInDate(LocalDate.now().plusMonths(1));
        app2.setMonthlyIncome(5200.0);
        app2.setOccupation("Biomedical Researcher");
        app2.setNotes("Non-smoking, quiet graduate researcher starting at local research institute.");
        applicationRepository.save(app2);

        // 5. Sample Rental Agreement (for p6)
        RentalAgreement agreement1 = new RentalAgreement();
        agreement1.setProperty(p6);
        agreement1.setTenant(tenant1);
        agreement1.setManager(manager2);
        agreement1.setStartDate(LocalDate.now().minusMonths(3));
        agreement1.setEndDate(LocalDate.now().plusMonths(9));
        agreement1.setMonthlyRent(4900.0);
        agreement1.setSecurityDeposit(4900.0);
        agreement1.setTermsAndConditions("1. Rent is due on the 1st of each calendar month.\n2. Subletting is strictly prohibited without prior written consent.\n3. Routine property inspection every 6 months.\n4. Utilities included: Water, Trash, and Building Maintenance.");
        agreement1.setStatus(AgreementStatus.ACTIVE);
        agreementRepository.save(agreement1);

        // 6. Sample Messages
        Message msg1 = new Message(tenant1, manager1, p1, "Parking Spot Inquiry",
                "Hello Sarah, I loved the virtual tour of the Downtown Loft. Does the unit include an assigned parking stall in the underground garage?");
        msg1.setRead(true);

        Message msg2 = new Message(manager1, tenant1, p1, "Re: Parking Spot Inquiry",
                "Hi Alex! Yes, the apartment comes with one designated covered parking stall and access to guest parking.");
        msg2.setRead(true);

        Message msg3 = new Message(tenant2, manager2, p3, "Move-in date flexibility",
                "Hi David, is there any flexibility to move in a week earlier on the Seattle studio?");
        msg3.setRead(false);

        messageRepository.saveAll(Arrays.asList(msg1, msg2, msg3));

        // 7. Sample Inquiries & Appointments
        PropertyInquiry inq1 = new PropertyInquiry();
        inq1.setProperty(p2);
        inq1.setUser(tenant1);
        inq1.setSenderName("Alex Johnson");
        inq1.setSenderEmail("tenant@realestate.com");
        inq1.setSenderPhone("+1 (555) 987-6543");
        inq1.setSubject("Pet policy and solar savings inquiry");
        inq1.setMessage("Hi Sarah, are small dogs permitted at the Modern Sunset Villa, and how much does the solar array cover?");
        inq1.setInquiryType("PROPERTY");
        inq1.setStatus(InquiryStatus.NEW);

        PropertyInquiry inq2 = new PropertyInquiry();
        inq2.setSenderName("Sophia Martinez");
        inq2.setSenderEmail("sophia.martinez@example.com");
        inq2.setSenderPhone("+1 (555) 412-8890");
        inq2.setSubject("Corporate relocation housing assistance");
        inq2.setMessage("Hello EstateHub team, our company is relocating 4 engineers to San Francisco next quarter. Do you offer corporate lease packages?");
        inq2.setInquiryType("GENERAL");
        inq2.setStatus(InquiryStatus.CONTACTED);

        inquiryRepository.saveAll(Arrays.asList(inq1, inq2));

        Appointment appt1 = new Appointment();
        appt1.setProperty(p1);
        appt1.setVisitor(tenant1);
        appt1.setAgent(manager1);
        appt1.setVisitorName("Alex Johnson");
        appt1.setVisitorEmail("tenant@realestate.com");
        appt1.setVisitorPhone("+1 (555) 987-6543");
        appt1.setAppointmentDate(LocalDate.now().plusDays(3));
        appt1.setTimeSlot("10:30 AM - 11:15 AM");
        appt1.setNotes("Interested in checking garage access and natural lighting.");
        appt1.setStatus(AppointmentStatus.CONFIRMED);

        Appointment appt2 = new Appointment();
        appt2.setProperty(p4);
        appt2.setVisitor(tenant2);
        appt2.setAgent(manager2);
        appt2.setVisitorName("Emily Davis");
        appt2.setVisitorEmail("emily@realestate.com");
        appt2.setVisitorPhone("+1 (555) 876-5432");
        appt2.setAppointmentDate(LocalDate.now().plusDays(5));
        appt2.setTimeSlot("03:00 PM - 03:45 PM");
        appt2.setNotes("Would like to tour the balcony and fitness amenities.");
        appt2.setStatus(AppointmentStatus.PENDING);

        appointmentRepository.saveAll(Arrays.asList(appt1, appt2));

        // 8. Sample Notifications
        Notification notif1 = new Notification(tenant1, "Application Approved",
                "Congratulations! Your application for 'Luxury Downtown Loft' has been approved by the manager.", "/tenant/applications");
        Notification notif2 = new Notification(manager1, "New Property Listing Pending",
                "Your listing 'Newly Renovated Townhouse' has been submitted for Admin approval.", "/manager/properties");
        Notification notif3 = new Notification(tenant2, "Welcome to EstateHub",
                "Thank you for registering! Explore verified listings and apply online with ease.", "/tenant/search");

        notificationRepository.saveAll(Arrays.asList(notif1, notif2, notif3));

        // 9. Activity Logs
        ActivityLog log1 = new ActivityLog(admin, "SYSTEM_INIT", "Database initialized with normalized schema, sample properties, inquiries, and tours.");
        ActivityLog log2 = new ActivityLog(manager1, "PROPERTY_SUBMITTED", "Submitted 'Newly Renovated Townhouse' for approval.");
        ActivityLog log3 = new ActivityLog(tenant1, "APPLICATION_SUBMITTED", "Submitted rental application for 'Luxury Downtown Loft'.");
        ActivityLog log4 = new ActivityLog(manager1, "APPLICATION_APPROVED", "Approved rental application for tenant Alex Johnson.");

        activityLogRepository.saveAll(Arrays.asList(log1, log2, log3, log4));

        System.out.println(">>> Sample data successfully initialized!");
    }

    private void seedCategories() {
        List<PropertyCategory> categories = Arrays.asList(
                new PropertyCategory("Apartment", "apartment", "Modern city apartments and high-rise lofts", "bi-building",
                        "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=600&q=80"),
                new PropertyCategory("Villa", "villa", "Spacious private villas with gardens and pools", "bi-house-heart",
                        "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=600&q=80"),
                new PropertyCategory("Condo", "condo", "Waterfront and amenity-rich condominiums", "bi-buildings",
                        "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=600&q=80"),
                new PropertyCategory("Studio", "studio", "Efficient open-plan studios near urban hubs", "bi-door-open",
                        "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=600&q=80"),
                new PropertyCategory("Townhouse", "townhouse", "Multi-level family townhomes in vibrant neighborhoods", "bi-houses",
                        "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=600&q=80")
        );
        categoryRepository.saveAll(categories);
    }

    private void backfillCategoriesAndImages() {
        List<Property> existing = propertyRepository.findAll();
        boolean changed = false;
        for (Property p : existing) {
            if (p.getCategory() == null && p.getPropertyType() != null) {
                categoryRepository.findByNameIgnoreCase(p.getPropertyType()).ifPresent(p::setCategory);
                changed = true;
            }
            if (p.getImages().isEmpty() && p.getImageUrl() != null && !p.getImageUrl().isBlank()) {
                p.getImages().add(new PropertyImage(p, p.getImageUrl(), "Main Exterior View", true, 1));
                changed = true;
            }
        }
        if (changed) {
            propertyRepository.saveAll(existing);
        }
    }

    private Property createPropertyWithGallery(
            String title, String description, String address, String city, String state, String zipCode,
            Double price, Double securityDeposit, Integer bedrooms, Integer bathrooms, Double areaSqFt,
            String propertyType, PropertyCategory category,
            String primaryImg, String img2, String img3,
            PropertyStatus status, User manager, Integer viewsCount, boolean featured) {

        Property p = new Property();
        p.setTitle(title);
        p.setDescription(description);
        p.setAddress(address);
        p.setCity(city);
        p.setState(state);
        p.setZipCode(zipCode);
        p.setPrice(price);
        p.setSecurityDeposit(securityDeposit);
        p.setBedrooms(bedrooms);
        p.setBathrooms(bathrooms);
        p.setAreaSqFt(areaSqFt);
        p.setPropertyType(propertyType);
        p.setCategory(category);
        p.setImageUrl(primaryImg);
        p.setStatus(status);
        p.setManager(manager);
        p.setViewsCount(viewsCount);
        p.setFeatured(featured);

        p.getImages().add(new PropertyImage(p, primaryImg, "Primary View", true, 1));
        p.getImages().add(new PropertyImage(p, img2, "Living Space & Interior", false, 2));
        p.getImages().add(new PropertyImage(p, img3, "Modern Kitchen & Finishes", false, 3));
        return p;
    }
}
