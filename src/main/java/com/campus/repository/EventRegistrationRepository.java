package com.campus.repository;

import com.campus.model.Event;
import com.campus.model.EventRegistration;
import com.campus.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    
    Optional<EventRegistration> findByEventAndUser(Event event, User user);
    
    Page<EventRegistration> findByUser(User user, Pageable pageable);
    
    long countByEvent(Event event);
    
    boolean existsByEventAndUser(Event event, User user);
}