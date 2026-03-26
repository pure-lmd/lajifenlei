package com.campus.waste.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 垃圾识别记录实体类
 */
@Data
@Entity
@Table(name = "recognition_record")
public class RecognitionRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;  // 用户
    
    @Column(nullable = false, length = 500)
    private String imageUrl;  // 图片 URL
    
    @Column(nullable = false, length = 50)
    private String wasteType;  // 垃圾类型：可回收物、厨余垃圾、有害垃圾、其他垃圾
    
    @Column(length = 500)
    private String suggestion;  // 投放建议
    
    @Column(length = 1000)
    private String note;  // 注意事项
    
    @Column(nullable = false)
    private Boolean success = true;  // 识别是否成功
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime recognitionTime;  // 识别时间
}
