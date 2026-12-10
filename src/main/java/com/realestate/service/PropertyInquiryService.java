package com.realestate.service;

import com.realestate.dao.PropertyInquiryDao;
import com.realestate.model.InquiryStatus;
import com.realestate.model.Property;
import com.realestate.model.User;
import com.realestate.util.ValidationUtil;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Service handling contact and property inquiries backed by JDBC PreparedStatement DAO.
 */
@Service
public class PropertyInquiryService {

    private final PropertyInquiryDao inquiryDao;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;

    public PropertyInquiryService(PropertyInquiryDao inquiryDao,
                                  NotificationService notificationService,
                                  ActivityLogService activityLogService) {
        this.inquiryDao = inquiryDao;
        this.notificationService = notificationService;
        this.activityLogService = activityLogService;
    }

    public long submitInquiry(Property property, User user, String senderName, String senderEmail,
                              String senderPhone, String subject, String message) {
        String cleanName = ValidationUtil.cleanText(senderName);
        String cleanEmail = ValidationUtil.cleanText(senderEmail);
        String cleanPhone = ValidationUtil.cleanText(senderPhone);
        String cleanSubject = ValidationUtil.cleanText(subject);
        String cleanMessage = ValidationUtil.cleanText(message);

        if (ValidationUtil.isBlank(cleanName)) {
            throw new IllegalArgumentException("Please enter your full name.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }
        if (!ValidationUtil.isValidPhoneOrEmpty(cleanPhone)) {
            throw new IllegalArgumentException("Please provide a valid phone number.");
        }
        if (ValidationUtil.isBlank(cleanMessage) || cleanMessage.length() < 10) {
            throw new IllegalArgumentException("Please enter a message of at least 10 characters.");
        }

        String inquiryType = property != null ? "PROPERTY" : "GENERAL";
        if (ValidationUtil.isBlank(cleanSubject)) {
            cleanSubject = property != null
                    ? "Inquiry about " + property.getTitle()
                    : "General Real Estate Inquiry";
        }

        try {
            long id = inquiryDao.save(
                    property != null ? property.getId() : null,
                    user != null ? user.getId() : null,
                    cleanName,
                    cleanEmail,
                    cleanPhone,
                    cleanSubject,
                    cleanMessage,
                    inquiryType
            );

            if (property != null && property.getManager() != null) {
                notificationService.sendNotification(
                        property.getManager(),
                        "New Property Inquiry",
                        cleanName + " sent an inquiry about '" + property.getTitle() + "'.",
                        "/manager/inquiries"
                );
            }
            activityLogService.logActivity(user, "INQUIRY_SUBMITTED",
                    "Submitted " + inquiryType.toLowerCase() + " inquiry from " + cleanEmail);
            return id;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save inquiry to database: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> getAllInquiries() {
        return inquiryDao.findAllWithDetails();
    }

    public List<Map<String, Object>> getManagerInquiries(User manager) {
        return inquiryDao.findByManagerId(manager.getId());
    }

    public boolean updateStatus(long inquiryId, InquiryStatus status) {
        return inquiryDao.updateStatus(inquiryId, status.name());
    }

    public long countNewInquiries() {
        return inquiryDao.countByStatus(InquiryStatus.NEW.name());
    }
}
