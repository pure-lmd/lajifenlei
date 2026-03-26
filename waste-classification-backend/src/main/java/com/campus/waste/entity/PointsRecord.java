package com.campus.waste.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 积分记录实体类
 */
@Data
@Entity
@Table(name = "points_record")
public class PointsRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;  // 用户
    
    @Column(nullable = false)
    private Integer points;  // 积分变动数量（正数：增加，负数：减少）
    
    @Column(nullable = false, length = 50)
    private String type;  // 类型：CHECK_IN-打卡，QUIZ-答题，RECOGNITION-识别，EXCHANGE-兑换
    
    @Column(length = 200)
    private String description;  // 描述
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createTime;  // 创建时间
    
    @Column(nullable = false)
    private Integer balance;  // 变动后余额
}
