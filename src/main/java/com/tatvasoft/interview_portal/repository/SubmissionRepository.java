package com.tatvasoft.interview_portal.repository;

import com.tatvasoft.interview_portal.entity.Submission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    Optional<Submission> findByAssessmentId(Long assessmentId);

    @Query("SELECT s FROM Submission s LEFT JOIN s.assessment a LEFT JOIN s.candidate c WHERE " +
            "(:search IS NULL OR :search = '' OR " +
            "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(s.output) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(s.aiFeedback) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Submission> findSubmissionsPaged(@Param("search") String search, Pageable pageable);
}
