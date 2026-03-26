package com.campus.waste.repository;

import com.campus.waste.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动 Repository
 */
@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    
    List<Activity> findByStatusOrderByActivityTimeDesc(String status);
    
    List<Activity> findByRegistrationDeadlineAfterOrderByRegistrationDeadlineAsc(LocalDateTime deadline);
}
