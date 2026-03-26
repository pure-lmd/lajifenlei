package com.campus.waste.repository;

import com.campus.waste.entity.ActivityRegistration;
import com.campus.waste.entity.Activity;
import com.campus.waste.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 活动报名 Repository
 */
@Repository
public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {
    
    Optional<ActivityRegistration> findByUserIdAndActivityId(Long userId, Long activityId);
    
    List<ActivityRegistration> findByUserId(Long userId);
    
    List<ActivityRegistration> findByActivityId(Long activityId);
    
    long countByActivityIdAndStatus(Long activityId, String status);
}
