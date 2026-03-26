package com.campus.waste.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 活动报名实体类
 */
@Data
@Entity
@Table(name = "activity_registration")
public class ActivityRegistration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;  // 用户
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;  // 活动
    
    @Column(nullable = false)
    private String status;  // 状态：REGISTERED-已报名，CANCELLED-已取消
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime registrationTime;  // 报名时间
}
