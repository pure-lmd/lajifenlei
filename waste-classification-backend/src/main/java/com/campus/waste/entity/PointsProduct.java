package com.campus.waste.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分商品实体类
 */
@Data
@Entity
@Table(name = "points_product")
public class PointsProduct {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String name;  // 商品名称
    
    @Column(nullable = false)
    private Integer requiredPoints;  // 所需积分
    
    @Column(nullable = false)
    private Integer stock = 0;  // 库存

    @Column(length = 50)
    private String type;  // 商品分类：study-学习用品，daily-生活用品，sports-运动用品，other-其他

    @Column(length = 500)
    private String imageUrl;  // 商品图片 URL
    
    @Column(length = 1000)
    private String description;  // 商品描述
    
    @Column(nullable = false)
    private Boolean enabled = true;  // 是否上架
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createTime;  // 创建时间
    
    private LocalDateTime updateTime;  // 更新时间
}
