package com.campus.waste.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String studentId;  // 学号
    
    @Column(nullable = false, length = 100)
    private String name;      // 姓名
    
    @Column(nullable = false, length = 200)
    private String password;  // 密码 (加密存储)
    
    @Column(length = 50)
    private String className; // 班级
    
    @Column(nullable = false)
    private Integer points = 0;  // 积分
    
    @Column(nullable = false)
    private String role = "STUDENT";  // 角色：STUDENT-学生，ADMIN-管理员
    
    @Column(nullable = false)
    private Boolean enabled = true;  // 账号状态
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createTime;  // 注册时间
    
    private LocalDateTime lastLoginTime;  // 最后登录时间
}
