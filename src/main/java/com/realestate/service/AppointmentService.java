package com.realestate.service;

import com.realestate.dao.AppointmentDao;
import com.realestate.model.AppointmentStatus;
import com.realestate.model.Property;
import com.realestate.model.User;
import com.realestate.util.ValidationUtil;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Service handling property tour/viewing appointments backed by JDBC PreparedStatement DAO.
 */
@Service
public class AppointmentService {

    private final AppointmentDao appointmentDao;
    private final NotificationService notificationService;
    private final ActivityLogService activityLogService;

    public AppointmentService(AppointmentDao appointmentDao,
                              NotificationService notificationService,
                              ActivityLogService activityLogService) {
        this.appointmentDao = appointmentDao;
        this.notificationService = notificationService;
        this.activityLogService = activityLogService;
    }

    public long scheduleAppointment(Property property, User visitor, String visitorName,
                                    String visitorEmail, String visitorPhone, LocalDate appointmentDate,
                                    String timeSlot, String notes) {
        if (property == null) {
            throw new IllegalArgumentException("Property is required to schedule a viewing.");
        }
        String cleanName = ValidationUtil.cleanText(visitorName);
        String cleanEmail = ValidationUtil.cleanText(visitorEmail);
        String cleanPhone = ValidationUtil.cleanText(visitorPhone);
        String cleanSlot = ValidationUtil.cleanText(timeSlot);

        if (ValidationUtil.isBlank(cleanName)) {
            throw new IllegalArgumentException("Visitor name is required.");
        }
        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPhoneOrEmpty(cleanPhone)) {
            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
        if (appointmentDate == null || appointmentDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Please choose today or a future date for the property tour.");
        }
        if (ValidationUtil.isBlank(cleanSlot)) {
            throw new IllegalArgumentException("Please select a preferred time slot.");
        }

        try {
            long id = appointmentDao.save(
                    property.getId(),
                    visitor != null ? visitor.getId() : null,
                    property.getManager().getId(),
                    cleanName,
                    cleanEmail,
                    cleanPhone,
                    appointmentDate,
                    cleanSlot,
                    ValidationUtil.cleanText(notes)
            );

            notificationService.sendNotification(
                    property.getManager(),
                    "New Property Tour Request",
                    cleanName + " requested a viewing of '" + property.getTitle() + "' on " + appointmentDate + " (" + cleanSlot + ").",
                    "/manager/inquiries"
            );
            activityLogService.logActivity(visitor, "APPOINTMENT_SCHEDULED",
                    "Scheduled tour for '" + property.getTitle() + "' on " + appointmentDate);
            return id;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to schedule appointment: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> getAllAppointments() {
        return appointmentDao.findAllWithDetails();
    }

    public List<Map<String, Object>> getAgentAppointments(User agent) {
        return appointmentDao.findByAgentId(agent.getId());
    }

    public boolean updateStatus(long appointmentId, AppointmentStatus status) {
        return appointmentDao.updateStatus(appointmentId, status.name());
    }
}
