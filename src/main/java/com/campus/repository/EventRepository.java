package com.campus.repository;

import com.campus.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    Page<Event> findByIsActiveTrue(Pageable pageable);
    
    Page<Event> findByEventTypeAndIsActiveTrue(String eventType, Pageable pageable);
    
    Page<Event> findByDepartmentAndIsActiveTrue(String department, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE e.startDateTime >= :now AND e.isActive = true ORDER BY e.startDateTime ASC")
    Page<Event> findUpcomingEvents(@Param("now") LocalDateTime now, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE e.department = :department OR e.department IS NULL")
    Page<Event> findByDepartmentOrNull(@Param("department") String department, Pageable pageable);
    
    List<Event> findByStartDateTimeBetween(LocalDateTime start, LocalDateTime end);
}