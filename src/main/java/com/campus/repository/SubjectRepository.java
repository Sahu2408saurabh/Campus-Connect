package com.campus.repository;

import com.campus.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findByName(String name);
    List<Subject> findByDepartment(String department);
    List<Subject> findByDepartmentAndSemester(String department, String semester);
    boolean existsByName(String name);
}