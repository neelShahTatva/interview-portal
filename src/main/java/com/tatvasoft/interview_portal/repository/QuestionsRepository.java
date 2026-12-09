package com.tatvasoft.interview_portal.repository;

import com.tatvasoft.interview_portal.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuestionsRepository extends JpaRepository<Question, Long> {
    List<Question> findByIdIn(List<Long> ids);

    Optional<Question> findByIdAndIsDeletedFalse(Long id);

    List<Question> findByIsDeletedFalse();

    @Query(value = "SELECT DISTINCT q FROM Question q LEFT JOIN q.categories c WHERE q.isDeleted = false " +
            "AND (:search IS NULL OR :search = '' OR LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND (:difficulty IS NULL OR :difficulty = '' OR q.difficulty = :difficulty) " +
            "AND (:categoryId IS NULL OR c.id = :categoryId) " +
            "AND (:isActive IS NULL OR q.isActive = :isActive)",
            countQuery = "SELECT COUNT(DISTINCT q) FROM Question q LEFT JOIN q.categories c WHERE q.isDeleted = false " +
            "AND (:search IS NULL OR :search = '' OR LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
            "AND (:difficulty IS NULL OR :difficulty = '' OR q.difficulty = :difficulty) " +
            "AND (:categoryId IS NULL OR c.id = :categoryId) " +
            "AND (:isActive IS NULL OR q.isActive = :isActive)")
    Page<Question> findQuestionsPaged(
            @Param("search") String search,
            @Param("difficulty") String difficulty,
            @Param("categoryId") Long categoryId,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );
}
