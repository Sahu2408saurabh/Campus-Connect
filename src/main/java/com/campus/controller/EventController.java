package com.campus.controller;

import com.campus.dto.EventRequest;
import com.campus.dto.EventResponse;
import com.campus.dto.EventRegistrationRequest;
import com.campus.security.SecurityUtils;
import com.campus.service.EventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "http://localhost:5173")
public class EventController {
    
    @Autowired
    private EventService eventService;
    
    // ONLY ADMIN can create events
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(eventService.createEvent(request, userId));
    }
    
    // Anyone can view events
    @GetMapping
    public ResponseEntity<Page<EventResponse>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(eventService.getAllEvents(page, size));
    }
    
    @GetMapping("/upcoming")
    public ResponseEntity<Page<EventResponse>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(eventService.getUpcomingEvents(page, size));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable Long id) {
        Long userId = null;
        try {
            userId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // User not authenticated
        }
        return ResponseEntity.ok(eventService.getEventById(id, userId));
    }
    
    // Anyone can register (with details)
    @PostMapping("/{id}/register")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EventResponse> registerForEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRegistrationRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(eventService.registerForEvent(id, userId, request));
    }
    
    @DeleteMapping("/{id}/register")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> cancelRegistration(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        eventService.cancelRegistration(id, userId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/my-registrations")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<EventResponse>> getMyRegistrations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(eventService.getMyRegistrations(userId, page, size));
    }
}