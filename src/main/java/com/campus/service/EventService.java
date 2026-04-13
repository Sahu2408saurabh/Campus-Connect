package com.campus.service;

import com.campus.dto.EventRegistrationRequest;
import com.campus.dto.EventRequest;
import com.campus.dto.EventResponse;
import com.campus.model.Event;
import com.campus.model.EventRegistration;
import com.campus.model.User;
import com.campus.repository.EventRegistrationRepository;
import com.campus.repository.EventRepository;
import com.campus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class EventService {
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private EventRegistrationRepository registrationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Transactional
    public EventResponse createEvent(EventRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if user is ADMIN
        boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ADMIN"));
        if (!isAdmin) {
            throw new RuntimeException("Only admin can create events");
        }
        
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setEventType(request.getEventType());
        event.setDepartment(request.getDepartment());
        event.setMaxParticipants(request.getMaxParticipants());
        event.setOrganizerName(request.getOrganizerName());
        event.setOrganizerEmail(request.getOrganizerEmail());
        event.setRegistrationFee(request.getRegistrationFee() != null ? request.getRegistrationFee() : 0.0);
        event.setContactNumber(request.getContactNumber());
        event.setCreatedBy(user);
        
        Event savedEvent = eventRepository.save(event);
        return convertToResponse(savedEvent, null);
    }
    
    public Page<EventResponse> getAllEvents(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDateTime").ascending());
        return eventRepository.findByIsActiveTrue(pageable)
                .map(event -> convertToResponse(event, null));
    }
    
    public Page<EventResponse> getUpcomingEvents(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return eventRepository.findUpcomingEvents(LocalDateTime.now(), pageable)
                .map(event -> convertToResponse(event, null));
    }
    
    public EventResponse getEventById(Long id, Long userId) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        Boolean isRegistered = null;
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                isRegistered = registrationRepository.existsByEventAndUser(event, user);
            }
        }
        
        return convertToResponse(event, isRegistered);
    }
    
    @Transactional
    public EventResponse registerForEvent(Long eventId, Long userId, EventRegistrationRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if already registered
        if (registrationRepository.existsByEventAndUser(event, user)) {
            throw new RuntimeException("Already registered for this event");
        }
        
        // Check seats availability
        if (event.getMaxParticipants() != null) {
            long registeredCount = registrationRepository.countByEvent(event);
            if (registeredCount >= event.getMaxParticipants()) {
                throw new RuntimeException("Event is full");
            }
            event.setCurrentParticipants((int) registeredCount + 1);
            eventRepository.save(event);
        }
        
        // Create registration with details
        EventRegistration registration = new EventRegistration();
        registration.setEvent(event);
        registration.setUser(user);
        registration.setRegistrantFullName(request.getFullName());
        registration.setRegistrantEmail(request.getEmail());
        registration.setRegistrantPhone(request.getPhoneNumber());
        registration.setRegistrantEnrollment(request.getEnrollmentNumber());
        registration.setRegistrantDepartment(request.getDepartment());
        registration.setRegistrantSemester(request.getSemester());
        registration.setRegistrantCollege(request.getCollegeName());
        registration.setRegistrationNumber("REG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        registration.setPaymentMethod(request.getPaymentMethod());
        
        // Handle dummy payment
        if (event.getRegistrationFee() > 0) {
            if ("ONLINE".equals(request.getPaymentMethod()) && request.getTransactionId() != null) {
                registration.setPaymentStatus("COMPLETED");
                registration.setTransactionId(request.getTransactionId());
                registration.setAmountPaid(event.getRegistrationFee());
            } else {
                registration.setPaymentStatus("PENDING");
                registration.setAmountPaid(event.getRegistrationFee());
            }
        } else {
            registration.setPaymentStatus("COMPLETED");
            registration.setAmountPaid(0.0);
        }
        
        registrationRepository.save(registration);
        
        return convertToResponse(event, true);
    }
    
    @Transactional
    public void cancelRegistration(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        EventRegistration registration = registrationRepository.findByEventAndUser(event, user)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        registration.setPaymentStatus("CANCELLED");
        registrationRepository.save(registration);
        
        if (event.getCurrentParticipants() > 0) {
            event.setCurrentParticipants(event.getCurrentParticipants() - 1);
            eventRepository.save(event);
        }
    }
    
    public Page<EventResponse> getMyRegistrations(Long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("registeredAt").descending());
        return registrationRepository.findByUser(user, pageable)
                .map(reg -> convertToResponse(reg.getEvent(), true));
    }
    
    private EventResponse convertToResponse(Event event, Boolean isRegistered) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setLocation(event.getLocation());
        response.setStartDateTime(event.getStartDateTime());
        response.setEndDateTime(event.getEndDateTime());
        response.setEventType(event.getEventType());
        response.setDepartment(event.getDepartment());
        response.setMaxParticipants(event.getMaxParticipants());
        response.setCurrentParticipants(event.getCurrentParticipants());
        response.setOrganizerName(event.getOrganizerName());
        response.setOrganizerEmail(event.getOrganizerEmail());
        response.setRegistrationFee(event.getRegistrationFee());
        response.setContactNumber(event.getContactNumber());
        response.setCreatedBy(event.getCreatedBy() != null ? event.getCreatedBy().getFullName() : null);
        response.setCreatedAt(event.getCreatedAt());
        
        if (isRegistered != null) {
            response.setRegistered(isRegistered);
        }
        
        if (event.getMaxParticipants() != null) {
            response.setAvailableSeats(event.getMaxParticipants() - event.getCurrentParticipants());
        }
        
        return response;
    }
}