package com.campus.waste.repository;

import com.campus.waste.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户 Repository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByStudentId(String studentId);

    boolean existsByStudentId(String studentId);

    Page<User> findByStudentIdContainingOrNameContaining(String studentId, String name, Pageable pageable);

    Page<User> findByClassNameContaining(String className, Pageable pageable);

    Page<User> findByStudentIdContainingOrNameContainingAndClassNameContaining(String studentId, String name, String className, Pageable pageable);
}
