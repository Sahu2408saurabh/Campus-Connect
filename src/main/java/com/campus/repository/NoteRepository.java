package com.campus.repository;

import com.campus.model.Note;
import com.campus.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    
    Page<Note> findByIsApprovedTrue(Pageable pageable);
    
    Page<Note> findByUserAndIsApproved(User user, Boolean isApproved, Pageable pageable);
    
    Page<Note> findByDepartmentAndSemester(String department, String semester, Pageable pageable);
    
    Page<Note> findBySubjectNameContainingIgnoreCase(String subject, Pageable pageable);
    
    Page<Note> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description, Pageable pageable);
    
    @Query("SELECT n FROM Note n WHERE n.isApproved = true ORDER BY n.downloadCount DESC")
    Page<Note> findMostDownloaded(Pageable pageable);
    
    @Query("SELECT n FROM Note n WHERE n.isApproved = true ORDER BY n.averageRating DESC")
    Page<Note> findTopRated(Pageable pageable);
    
    @Query("SELECT n FROM Note n WHERE n.isApproved = true AND (n.department = :department OR n.department IS NULL)")
    Page<Note> findByDepartment(@Param("department") String department, Pageable pageable);
    
    long countByUser(User user);
}