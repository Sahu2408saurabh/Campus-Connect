package com.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_registrations")
public class EventRegistration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // Registration details
    @Column(nullable = false)
    private String registrantFullName;
    
    @Column(nullable = false)
    private String registrantEmail;
    
    @Column(nullable = false)
    private String registrantPhone;
    
    private String registrantEnrollment;
    
    private String registrantDepartment;
    
    private String registrantSemester;
    
    private String registrantCollege;
    
    private String registrationNumber;
    
    private String paymentStatus = "PENDING"; // PENDING, COMPLETED, CANCELLED
    
    private String paymentMethod = "OFFLINE";
    
    private String transactionId;
    
    private Double amountPaid = 0.0;
    
    @Column(name = "registered_at")
    private LocalDateTime registeredAt;
    
    public EventRegistration() {}
    
    @PrePersist
    protected void onCreate() {
        registeredAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public String getRegistrantFullName() { return registrantFullName; }
    public void setRegistrantFullName(String registrantFullName) { this.registrantFullName = registrantFullName; }
    
    public String getRegistrantEmail() { return registrantEmail; }
    public void setRegistrantEmail(String registrantEmail) { this.registrantEmail = registrantEmail; }
    
    public String getRegistrantPhone() { return registrantPhone; }
    public void setRegistrantPhone(String registrantPhone) { this.registrantPhone = registrantPhone; }
    
    public String getRegistrantEnrollment() { return registrantEnrollment; }
    public void setRegistrantEnrollment(String registrantEnrollment) { this.registrantEnrollment = registrantEnrollment; }
    
    public String getRegistrantDepartment() { return registrantDepartment; }
    public void setRegistrantDepartment(String registrantDepartment) { this.registrantDepartment = registrantDepartment; }
    
    public String getRegistrantSemester() { return registrantSemester; }
    public void setRegistrantSemester(String registrantSemester) { this.registrantSemester = registrantSemester; }
    
    public String getRegistrantCollege() { return registrantCollege; }
    public void setRegistrantCollege(String registrantCollege) { this.registrantCollege = registrantCollege; }
    
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public Double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(Double amountPaid) { this.amountPaid = amountPaid; }
    
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
}