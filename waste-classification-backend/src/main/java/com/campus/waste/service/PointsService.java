package com.campus.waste.service;

import com.campus.waste.entity.PointsRecord;
import com.campus.waste.entity.User;
import com.campus.waste.repository.PointsRecordRepository;
import com.campus.waste.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 积分服务
 */
@Service
public class PointsService {
    
    private final PointsRecordRepository pointsRecordRepository;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    
    public PointsService(PointsRecordRepository pointsRecordRepository,
                        UserRepository userRepository,
                        RedisTemplate<String, Object> redisTemplate) {
        this.pointsRecordRepository = pointsRecordRepository;
        this.userRepository = userRepository;
        this.redisTemplate = redisTemplate;
    }
    
    /**
     * 根据 ID 获取用户
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
    
    /**
     * 增加积分
     */
    @Transactional
    public void addPoints(Long userId, Integer points, String type, String description) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 更新用户积分
        user.setPoints(user.getPoints() + points);
        userRepository.save(user);
        
        // 创建积分记录
        PointsRecord record = new PointsRecord();
        record.setUser(user);
        record.setPoints(points);
        record.setType(type);
        record.setDescription(description);
        record.setBalance(user.getPoints());
        
        pointsRecordRepository.save(record);
        
        // 更新 Redis 缓存
        updateUserCache(user);
    }
    
    /**
     * 减少积分（用于兑换）
     */
    @Transactional
    public void deductPoints(Long userId, Integer points, String type, String description) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (user.getPoints() < points) {
            throw new RuntimeException("积分不足");
        }
        
        // 更新用户积分
        user.setPoints(user.getPoints() - points);
        userRepository.save(user);
        
        // 创建积分记录（负数）
        PointsRecord record = new PointsRecord();
        record.setUser(user);
        record.setPoints(-points);
        record.setType(type);
        record.setDescription(description);
        record.setBalance(user.getPoints());
        
        pointsRecordRepository.save(record);
        
        // 更新 Redis 缓存
        updateUserCache(user);
    }
    
    /**
     * 每日打卡
     */
    @Transactional
    public boolean checkIn(Long userId, Integer points) {
        String key = "checkin:" + userId + ":" + LocalDate.now();
        Boolean exists = redisTemplate.hasKey(key);

        if (Boolean.TRUE.equals(exists)) {
            return false; // 今日已打卡
        }

        // 添加积分
        addPoints(userId, points, "CHECK_IN", "每日打卡");

        // 设置打卡标记（24 小时有效）
        redisTemplate.opsForValue().set(key, "1", 24, TimeUnit.HOURS);

        // 更新连续打卡天数
        updateCheckInStreak(userId);

        return true;
    }

    /**
     * 更新连续打卡天数
     */
    private void updateCheckInStreak(Long userId) {
        String streakKey = "checkin:streak:" + userId;
        String lastDateKey = "checkin:lastdate:" + userId;

        Object lastDateObj = redisTemplate.opsForValue().get(lastDateKey);
        Object streakObj = redisTemplate.opsForValue().get(streakKey);

        String lastDateStr = lastDateObj != null ? lastDateObj.toString() : null;
        int streak = 0;
        if (streakObj != null) {
            streak = Integer.parseInt(streakObj.toString());
        }

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        if (lastDateStr != null && lastDateStr.equals(yesterday.toString())) {
            // 昨天打卡过，连续天数 +1
            streak++;
        } else if (lastDateStr == null || !lastDateStr.equals(today.toString())) {
            // 第一次打卡或断签，重置为 1
            streak = 1;
        }
        // 今天已打卡过，保持不变

        redisTemplate.opsForValue().set(streakKey, String.valueOf(streak));
        redisTemplate.opsForValue().set(lastDateKey, today.toString());
    }
    
    /**
     * 获取用户的积分记录
     */
    @Transactional(readOnly = true)
    public Page<PointsRecord> getUserRecords(Long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return pointsRecordRepository.findByUser(user,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime")));
    }

    /**
     * 获取用户的积分记录（按类型筛选）
     */
    @Transactional(readOnly = true)
    public Page<PointsRecord> getUserRecordsByType(Long userId, String type, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return pointsRecordRepository.findByUserAndType(user, type,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime")));
    }
    
    /**
     * 获取用户的所有积分记录
     */
    @Transactional(readOnly = true)
    public List<PointsRecord> getUserRecordsAll(Long userId) {
        return pointsRecordRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
    
    /**
     * 更新用户缓存
     */
    private void updateUserCache(User user) {
        String key = "user:" + user.getId();
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("studentId", user.getStudentId());
        userData.put("name", user.getName());
        userData.put("className", user.getClassName());
        userData.put("points", user.getPoints());
        userData.put("role", user.getRole());

        redisTemplate.opsForValue().set(key, userData, 1, TimeUnit.HOURS);
    }

    /**
     * 获取连续打卡天数
     */
    @Transactional(readOnly = true)
    public int getConsecutiveCheckInDays(Long userId) {
        // 从 Redis 获取连续打卡天数
        String key = "checkin:streak:" + userId;
        Object streakObj = redisTemplate.opsForValue().get(key);
        if (streakObj == null) {
            return 0;
        }
        // 处理可能的 Integer 类型
        if (streakObj instanceof Integer) {
            return (Integer) streakObj;
        }
        String streakStr = streakObj.toString();
        if (streakStr.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(streakStr);
    }
}
