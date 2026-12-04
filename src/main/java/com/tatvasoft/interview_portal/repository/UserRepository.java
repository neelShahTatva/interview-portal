package com.tatvasoft.interview_portal.repository;

import com.tatvasoft.interview_portal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsernameAndIsDeletedFalse(String username);

    boolean existsByUsername(String username);

    Optional<User> findByEmailAndIsDeletedFalse(String email);

    Optional<User> findByResetToken(String resetToken);

    Optional<User> findByIdAndIsDeletedFalse(Long id);

    @Query("SELECT u FROM User u WHERE u.isDeleted = false " +
            "AND (:roleId IS NULL OR u.role.id = :roleId) " +
            "AND (:search IS NULL OR :search = '' OR " +
            "LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> findUsersPaged(@Param("search") String search, @Param("roleId") Long roleId, Pageable pageable);
}
