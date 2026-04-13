package com.campus.service;

import com.campus.dto.NoteRequest;
import com.campus.dto.NoteResponse;
import com.campus.dto.RatingRequest;
import com.campus.model.Note;
import com.campus.model.NoteRating;
import com.campus.model.Subject;
import com.campus.model.User;
import com.campus.repository.NoteRatingRepository;
import com.campus.repository.NoteRepository;
import com.campus.repository.SubjectRepository;
import com.campus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class NoteService {
    
    @Autowired
    private NoteRepository noteRepository;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private NoteRatingRepository ratingRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Value("${file.upload-dir:uploads/}")
    private String uploadDir;
    
    @Transactional
    public NoteResponse uploadNote(NoteRequest request, Long userId) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Save file - Use absolute path
        MultipartFile file = request.getFile();
        String originalFileName = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        
        String fileName = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + fileExtension;
        
        // Create absolute path in project directory
        String projectDir = System.getProperty("user.dir");
        Path uploadPath = Paths.get(projectDir, "uploads", "notes");
        
        // Create directories if not exists
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            System.out.println("Created upload directory: " + uploadPath.toString());
        }
        
        Path filePath = uploadPath.resolve(fileName);
        file.transferTo(filePath.toFile());
        
        System.out.println("File saved to: " + filePath.toString());
        
        // Create note
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setDescription(request.getDescription());
        note.setFileUrl("/uploads/notes/" + fileName);
        note.setFileName(originalFileName);
        note.setFileType(file.getContentType());
        note.setFileSize(file.getSize());
        note.setUser(user);
        note.setSubjectName(request.getSubjectName());
        note.setSemester(request.getSemester());
        note.setDepartment(request.getDepartment());
        note.setApproved(true); // Auto-approve for now
        
        // Find or create subject
        if (request.getSubjectName() != null && !request.getSubjectName().isEmpty()) {
            Subject subject = subjectRepository.findByName(request.getSubjectName())
                    .orElseGet(() -> {
                        Subject newSubject = new Subject();
                        newSubject.setName(request.getSubjectName());
                        newSubject.setDepartment(request.getDepartment());
                        newSubject.setSemester(request.getSemester());
                        return subjectRepository.save(newSubject);
                    });
            note.setSubject(subject);
        }
        
        Note savedNote = noteRepository.save(note);
        return convertToResponse(savedNote);
    }
    
    // Rest of the methods remain the same...
    public Page<NoteResponse> getAllNotes(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        return noteRepository.findByIsApprovedTrue(pageable)
                .map(this::convertToResponse);
    }
    
    public NoteResponse getNoteById(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));
        return convertToResponse(note);
    }
    
    @Transactional
    public void incrementDownloadCount(Long noteId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));
        note.setDownloadCount(note.getDownloadCount() + 1);
        noteRepository.save(note);
    }
    
    @Transactional
    public NoteResponse rateNote(Long noteId, RatingRequest request, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        NoteRating existingRating = ratingRepository.findByNoteAndUser(note, user).orElse(null);
        
        if (existingRating != null) {
            existingRating.setRating(request.getRating());
            existingRating.setReview(request.getReview());
            ratingRepository.save(existingRating);
        } else {
            NoteRating rating = new NoteRating();
            rating.setNote(note);
            rating.setUser(user);
            rating.setRating(request.getRating());
            rating.setReview(request.getReview());
            ratingRepository.save(rating);
        }
        
        Double avgRating = ratingRepository.findAverageRatingByNote(note);
        long ratingCount = ratingRepository.countByNote(note);
        
        note.setAverageRating(avgRating != null ? avgRating : 0.0);
        note.setRatingCount((int) ratingCount);
        noteRepository.save(note);
        
        return convertToResponse(note);
    }
    
    public Page<NoteResponse> searchNotes(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return noteRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query, pageable)
                .map(this::convertToResponse);
    }
    
    public Page<NoteResponse> getNotesByDepartment(String department, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return noteRepository.findByDepartment(department, pageable)
                .map(this::convertToResponse);
    }
    
    private NoteResponse convertToResponse(Note note) {
        NoteResponse response = new NoteResponse();
        response.setId(note.getId());
        response.setTitle(note.getTitle());
        response.setDescription(note.getDescription());
        response.setFileUrl(note.getFileUrl());
        response.setFileName(note.getFileName());
        response.setFileType(note.getFileType());
        response.setFileSize(note.getFileSize());
        response.setSubjectName(note.getSubjectName());
        response.setSemester(note.getSemester());
        response.setDepartment(note.getDepartment());
        response.setDownloadCount(note.getDownloadCount());
        response.setAverageRating(note.getAverageRating());
        response.setRatingCount(note.getRatingCount());
        response.setUploadedBy(note.getUser().getFullName());
        response.setUploadedById(note.getUser().getId());
        response.setCreatedAt(note.getCreatedAt());
        return response;
    }
}