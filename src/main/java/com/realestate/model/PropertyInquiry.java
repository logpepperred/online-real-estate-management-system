package com.realestate.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Property & general contact inquiry entity backed by JDBC/JPA persistence.
 */
@Entity
@Table(name = "property_inquiries")
public class PropertyInquiry extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @NotBlank(message = "Name is required")
    @Column(name = "sender_name", nullable = false, length = 100)
    private String senderName;

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    @Column(name = "sender_email", nullable = false, length = 120)
    private String senderEmail;

    @Column(name = "sender_phone", length = 30)
    private String senderPhone;

    @Column(length = 150)
    private String subject;

    @NotBlank(message = "Message is required")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(name = "inquiry_type", nullable = false, length = 20)
    private String inquiryType = "GENERAL";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InquiryStatus status = InquiryStatus.NEW;

    public PropertyInquiry() {
    }

    @PrePersist
    protected void onCreateInquiry() {
        onCreateBase();
        if (this.status == null) {
            this.status = InquiryStatus.NEW;
        }
        if (this.inquiryType == null || this.inquiryType.isBlank()) {
            this.inquiryType = (this.property != null) ? "PROPERTY" : "GENERAL";
        }
    }

    @Override
    public String getEntitySummary() {
        return "Inquiry #" + id + " from " + senderName + " (" + status + ")";
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getInquiryType() {
        return inquiryType;
    }

    public void setInquiryType(String inquiryType) {
        this.inquiryType = inquiryType;
    }

    public InquiryStatus getStatus() {
        return status;
    }

    public void setStatus(InquiryStatus status) {
        this.status = status;
    }
}
