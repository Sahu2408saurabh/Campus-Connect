package com.campus.controller;

import com.campus.dto.NoteRequest;
import com.campus.dto.NoteResponse;
import com.campus.dto.RatingRequest;
import com.campus.security.SecurityUtils;
import com.campus.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class NoteController {
    
    @Autowired
    private NoteService noteService;
    
    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadNote(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "subjectName", required = false) String subjectName,
            @RequestParam(value = "semester", required = false) String semester,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam("file") MultipartFile file) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            
            NoteRequest request = new NoteRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setSubjectName(subjectName);
            request.setSemester(semester);
            request.setDepartment(department);
            request.setFile(file);
            
            NoteResponse response = noteService.uploadNote(request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error uploading note: " + e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<Page<NoteResponse>> getAllNotes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        return ResponseEntity.ok(noteService.getAllNotes(page, size, sortBy));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getNoteById(@PathVariable Long id) {
        try {
            NoteResponse note = noteService.getNoteById(id);
            return ResponseEntity.ok(note);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
    
    @PostMapping("/{id}/download")
    public ResponseEntity<?> downloadNote(@PathVariable Long id) {
        noteService.incrementDownloadCount(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/rate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> rateNote(@PathVariable Long id, @Valid @RequestBody RatingRequest request) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            NoteResponse response = noteService.rateNote(id, request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<NoteResponse>> searchNotes(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(noteService.searchNotes(q, page, size));
    }
    
    @GetMapping("/department/{department}")
    public ResponseEntity<Page<NoteResponse>> getNotesByDepartment(
            @PathVariable String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(noteService.getNotesByDepartment(department, page, size));
    }
}