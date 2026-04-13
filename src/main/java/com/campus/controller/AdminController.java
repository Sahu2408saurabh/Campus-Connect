package com.campus.controller;

import com.campus.model.*;
import com.campus.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true", allowedHeaders = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NoteRepository noteRepository;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private ComplaintRepository complaintRepository;
    
    @Autowired
    private EventRegistrationRepository registrationRepository;
    
    // Dashboard Stats
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", userRepository.count());
            stats.put("totalNotes", noteRepository.count());
            stats.put("totalEvents", eventRepository.count());
            stats.put("totalComplaints", complaintRepository.count());
            stats.put("pendingComplaints", complaintRepository.countByStatus("PENDING"));
            stats.put("totalRegistrations", registrationRepository.count());
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    // Get All Users
    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            List<Map<String, Object>> response = new ArrayList<>();
            
            for (User user : users) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("fullName", user.getFullName());
                userMap.put("username", user.getUsername());
                userMap.put("email", user.getEmail());
                userMap.put("phoneNumber", user.getPhoneNumber());
                userMap.put("department", user.getDepartment());
                userMap.put("semester", user.getSemester());
                userMap.put("active", user.isActive());
                userMap.put("emailVerified", user.isEmailVerified());
                userMap.put("createdAt", user.getCreatedAt());
                
                // Get roles
                List<String> roles = new ArrayList<>();
                for (Role role : user.getRoles()) {
                    roles.add(role.getName());
                }
                userMap.put("roles", roles);
                
                response.add(userMap);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }
    
    // Get User by ID
    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOpt.get();
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("fullName", user.getFullName());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("phoneNumber", user.getPhoneNumber());
            userMap.put("department", user.getDepartment());
            userMap.put("semester", user.getSemester());
            userMap.put("active", user.isActive());
            userMap.put("emailVerified", user.isEmailVerified());
            userMap.put("createdAt", user.getCreatedAt());
            
            return ResponseEntity.ok(userMap);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    // Toggle User Status
    @PutMapping("/users/{id}/status")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOpt.get();
            user.setActive(request.get("active"));
            userRepository.save(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User status updated");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // Get All Notes
    @GetMapping("/notes")
    public ResponseEntity<List<Map<String, Object>>> getAllNotes() {
        try {
            List<Note> notes = noteRepository.findAll();
            List<Map<String, Object>> response = new ArrayList<>();
            
            for (Note note : notes) {
                Map<String, Object> noteMap = new HashMap<>();
                noteMap.put("id", note.getId());
                noteMap.put("title", note.getTitle());
                noteMap.put("description", note.getDescription());
                noteMap.put("fileUrl", note.getFileUrl());
                noteMap.put("fileName", note.getFileName());
                noteMap.put("fileType", note.getFileType());
                noteMap.put("fileSize", note.getFileSize());
                noteMap.put("subjectName", note.getSubjectName());
                noteMap.put("semester", note.getSemester());
                noteMap.put("department", note.getDepartment());
                noteMap.put("downloadCount", note.getDownloadCount());
                noteMap.put("averageRating", note.getAverageRating());
                noteMap.put("ratingCount", note.getRatingCount());
                noteMap.put("approved", note.isApproved());
                noteMap.put("createdAt", note.getCreatedAt());
                
                if (note.getUser() != null) {
                    noteMap.put("uploadedBy", note.getUser().getFullName());
                    noteMap.put("uploadedById", note.getUser().getId());
                }
                
                response.add(noteMap);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }
    
    // Approve Note
    @PutMapping("/notes/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveNote(@PathVariable Long id) {
        try {
            Optional<Note> noteOpt = noteRepository.findById(id);
            if (noteOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Note note = noteOpt.get();
            note.setApproved(true);
            noteRepository.save(note);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Note approved");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // Delete Note
    @DeleteMapping("/notes/{id}")
    public ResponseEntity<Map<String, Object>> deleteNote(@PathVariable Long id) {
        try {
            noteRepository.deleteById(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Note deleted");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // Get All Complaints
    @GetMapping("/complaints")
    public ResponseEntity<List<Map<String, Object>>> getAllComplaints() {
        try {
            List<Complaint> complaints = complaintRepository.findAll();
            List<Map<String, Object>> response = new ArrayList<>();
            
            for (Complaint complaint : complaints) {
                Map<String, Object> complaintMap = new HashMap<>();
                complaintMap.put("id", complaint.getId());
                complaintMap.put("title", complaint.getTitle());
                complaintMap.put("description", complaint.getDescription());
                complaintMap.put("category", complaint.getCategory());
                complaintMap.put("status", complaint.getStatus());
                complaintMap.put("createdAt", complaint.getCreatedAt());
                
                if (complaint.getUser() != null) {
                    complaintMap.put("userName", complaint.getUser().getFullName());
                    complaintMap.put("userEmail", complaint.getUser().getEmail());
                }
                
                response.add(complaintMap);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }
    
    // Resolve Complaint
    @PutMapping("/complaints/{id}/resolve")
    public ResponseEntity<Map<String, Object>> resolveComplaint(@PathVariable Long id) {
        try {
            Optional<Complaint> complaintOpt = complaintRepository.findById(id);
            if (complaintOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Complaint complaint = complaintOpt.get();
            complaint.setStatus("RESOLVED");
            complaintRepository.save(complaint);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Complaint resolved");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // Get All Events
    @GetMapping("/events")
    public ResponseEntity<List<Map<String, Object>>> getAllEvents() {
        try {
            List<Event> events = eventRepository.findAll();
            List<Map<String, Object>> response = new ArrayList<>();
            
            for (Event event : events) {
                Map<String, Object> eventMap = new HashMap<>();
                eventMap.put("id", event.getId());
                eventMap.put("title", event.getTitle());
                eventMap.put("description", event.getDescription());
                eventMap.put("location", event.getLocation());
                eventMap.put("startDateTime", event.getStartDateTime());
                eventMap.put("endDateTime", event.getEndDateTime());
                eventMap.put("eventType", event.getEventType());
                eventMap.put("department", event.getDepartment());
                eventMap.put("maxParticipants", event.getMaxParticipants());
                eventMap.put("currentParticipants", event.getCurrentParticipants());
                eventMap.put("registrationFee", event.getRegistrationFee());
                eventMap.put("active", event.isActive());
                eventMap.put("createdAt", event.getCreatedAt());
                
                if (event.getCreatedBy() != null) {
                    eventMap.put("createdBy", event.getCreatedBy().getFullName());
                }
                
                response.add(eventMap);
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }
    
    // Delete Event
    @DeleteMapping("/events/{id}")
    public ResponseEntity<Map<String, Object>> deleteEvent(@PathVariable Long id) {
        try {
            eventRepository.deleteById(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Event deleted");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}