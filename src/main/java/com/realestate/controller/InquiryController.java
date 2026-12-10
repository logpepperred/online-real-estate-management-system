package com.realestate.controller;

import com.realestate.model.Property;
import com.realestate.model.User;
import com.realestate.service.AppointmentService;
import com.realestate.service.PropertyInquiryService;
import com.realestate.service.PropertyService;
import com.realestate.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Handles homepage contact inquiries, property-specific inquiries, and viewing tour appointments.
 */
@Controller
public class InquiryController {

    private final PropertyInquiryService inquiryService;
    private final AppointmentService appointmentService;
    private final PropertyService propertyService;
    private final UserService userService;

    public InquiryController(PropertyInquiryService inquiryService,
                             AppointmentService appointmentService,
                             PropertyService propertyService,
                             UserService userService) {
        this.inquiryService = inquiryService;
        this.appointmentService = appointmentService;
        this.propertyService = propertyService;
        this.userService = userService;
    }

    private User resolveCurrentUser(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return userService.findByEmail(auth.getName()).orElse(null);
        }
        return null;
    }

    @PostMapping("/contact")
    public String submitContactInquiry(@RequestParam("senderName") String senderName,
                                       @RequestParam("senderEmail") String senderEmail,
                                       @RequestParam(value = "senderPhone", required = false) String senderPhone,
                                       @RequestParam(value = "subject", required = false) String subject,
                                       @RequestParam("message") String message,
                                       Authentication auth,
                                       RedirectAttributes redirectAttributes) {
        try {
            User currentUser = resolveCurrentUser(auth);
            inquiryService.submitInquiry(null, currentUser, senderName, senderEmail, senderPhone, subject, message);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Thank you, " + senderName + "! Your message has been saved and our team will respond shortly.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not submit your inquiry: " + e.getMessage());
        }
        return "redirect:/#contact";
    }

    @PostMapping("/properties/{id}/inquire")
    public String submitPropertyInquiry(@PathVariable("id") Long propertyId,
                                        @RequestParam("senderName") String senderName,
                                        @RequestParam("senderEmail") String senderEmail,
                                        @RequestParam(value = "senderPhone", required = false) String senderPhone,
                                        @RequestParam(value = "subject", required = false) String subject,
                                        @RequestParam("message") String message,
                                        Authentication auth,
                                        RedirectAttributes redirectAttributes) {
        try {
            Property property = propertyService.findById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found."));
            User currentUser = resolveCurrentUser(auth);
            inquiryService.submitInquiry(property, currentUser, senderName, senderEmail, senderPhone, subject, message);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your inquiry for '" + property.getTitle() + "' has been sent to " + property.getManager().getName() + ".");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to send inquiry: " + e.getMessage());
        }
        return "redirect:/properties/" + propertyId + "#inquiry-panel";
    }

    @PostMapping("/properties/{id}/appointments")
    public String bookPropertyTour(@PathVariable("id") Long propertyId,
                                   @RequestParam("visitorName") String visitorName,
                                   @RequestParam("visitorEmail") String visitorEmail,
                                   @RequestParam(value = "visitorPhone", required = false) String visitorPhone,
                                   @RequestParam("appointmentDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate,
                                   @RequestParam("timeSlot") String timeSlot,
                                   @RequestParam(value = "notes", required = false) String notes,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes) {
        try {
            Property property = propertyService.findById(propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Property not found."));
            User currentUser = resolveCurrentUser(auth);
            appointmentService.scheduleAppointment(
                    property, currentUser, visitorName, visitorEmail, visitorPhone, appointmentDate, timeSlot, notes
            );
            redirectAttributes.addFlashAttribute("successMessage",
                    "Tour request confirmed for " + appointmentDate + " (" + timeSlot + ")! The property manager has been notified.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to book tour: " + e.getMessage());
        }
        return "redirect:/properties/" + propertyId + "#tour-panel";
    }
}
