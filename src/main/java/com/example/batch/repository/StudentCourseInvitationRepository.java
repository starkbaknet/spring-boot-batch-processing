package com.example.batch.repository;

import com.example.batch.model.StudentCourseInvitation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentCourseInvitationRepository extends JpaRepository<StudentCourseInvitation, Long> {
    Optional<StudentCourseInvitation> findByEmailIgnoreCaseAndCourseId(String email, Long courseId);
    List<StudentCourseInvitation> findByCourseIdAndIsUsedFalse(Long courseId);
    Page<StudentCourseInvitation> findByCourseIdAndIsUsedFalse(Long courseId, Pageable pageable);
}
