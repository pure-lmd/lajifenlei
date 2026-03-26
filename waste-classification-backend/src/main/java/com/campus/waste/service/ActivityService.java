package com.campus.waste.service;

import com.campus.waste.entity.Activity;
import com.campus.waste.entity.ActivityRegistration;
import com.campus.waste.entity.User;
import com.campus.waste.repository.ActivityRepository;
import com.campus.waste.repository.ActivityRegistrationRepository;
import com.campus.waste.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动服务
 */
@Service
public class ActivityService {
    
    private final ActivityRepository activityRepository;
    private final ActivityRegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    
    public ActivityService(ActivityRepository activityRepository,
                          ActivityRegistrationRepository registrationRepository,
                          UserRepository userRepository) {
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
    }
    
    /**
     * 获取所有活动
     */
    @Transactional(readOnly = true)
    public List<Activity> getAllActivities() {
        return activityRepository.findAll();
    }
    
    /**
     * 获取可报名的活动
     */
    @Transactional(readOnly = true)
    public List<Activity> getAvailableActivities() {
        return activityRepository.findByRegistrationDeadlineAfterOrderByRegistrationDeadlineAsc(
                LocalDateTime.now());
    }
    
    /**
     * 获取活动详情
     */
    @Transactional(readOnly = true)
    public Activity getActivityById(Long id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
    }

    /**
     * 获取活动报名人数
     */
    @Transactional(readOnly = true)
    public long getRegistrationCount(Long activityId) {
        return registrationRepository.countByActivityIdAndStatus(activityId, "REGISTERED");
    }
    
    /**
     * 报名参加活动
     */
    @Transactional
    public ActivityRegistration registerActivity(Long userId, Long activityId) {
        Activity activity = getActivityById(activityId);
        
        // 检查报名是否截止
        if (activity.getRegistrationDeadline().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("报名已截止");
        }
        
        // 检查活动状态
        if ("CANCELLED".equals(activity.getStatus()) || "FINISHED".equals(activity.getStatus())) {
            throw new RuntimeException("活动已取消或结束");
        }
        
        // 检查是否已报名
        if (registrationRepository.findByUserIdAndActivityId(userId, activityId).isPresent()) {
            throw new RuntimeException("您已报名该活动");
        }
        
        // 检查人数限制
        if (activity.getMaxParticipants() > 0) {
            long currentCount = registrationRepository.countByActivityIdAndStatus(activityId, "REGISTERED");
            if (currentCount >= activity.getMaxParticipants()) {
                throw new RuntimeException("报名人数已满");
            }
        }
        
        // 创建报名记录
        ActivityRegistration registration = new ActivityRegistration();
        registration.setUser(userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在")));
        registration.setActivity(activity);
        registration.setStatus("REGISTERED");
        
        return registrationRepository.save(registration);
    }
    
    /**
     * 取消报名
     */
    @Transactional
    public void cancelRegistration(Long userId, Long activityId) {
        ActivityRegistration registration = registrationRepository.findByUserIdAndActivityId(userId, activityId)
                .orElseThrow(() -> new RuntimeException("您未报名该活动"));
        
        if ("CANCELLED".equals(registration.getStatus())) {
            throw new RuntimeException("您已取消报名");
        }
        
        registration.setStatus("CANCELLED");
        registrationRepository.save(registration);
    }
    
    /**
     * 获取用户的报名记录
     */
    @Transactional(readOnly = true)
    public List<ActivityRegistration> getUserRegistrations(Long userId) {
        return registrationRepository.findByUserId(userId);
    }
    
    /**
     * 获取活动的报名名单
     */
    @Transactional(readOnly = true)
    public List<ActivityRegistration> getActivityRegistrations(Long activityId) {
        return registrationRepository.findByActivityId(activityId);
    }
    
    /**
     * 保存活动（管理员）
     */
    @Transactional
    public Activity saveActivity(Activity activity) {
        return activityRepository.save(activity);
    }
    
    /**
     * 删除活动
     */
    @Transactional
    public void deleteActivity(Long id) {
        activityRepository.deleteById(id);
    }
    
    /**
     * 更新活动状态
     */
    @Transactional
    public void updateActivityStatus(Long id, String status) {
        Activity activity = getActivityById(id);
        activity.setStatus(status);
        activity.setUpdateTime(LocalDateTime.now());
        activityRepository.save(activity);
    }
}
