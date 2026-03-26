package com.campus.waste.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 兑换订单实体类
 */
@Data
@Entity
@Table(name = "exchange_order")
public class ExchangeOrder {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String orderNo;  // 订单号
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;  // 用户
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private PointsProduct product;  // 商品
    
    @Column(nullable = false)
    private Integer points;  // 使用积分
    
    @Column(nullable = false)
    private String status;  // 状态：PENDING-待审核，APPROVED-已审核，DELIVERED-已发放，CANCELLED-已取消
    
    @Column(length = 500)
    private String remark;  // 审核意见/拒绝原因
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createTime;  // 兑换时间
    
    private LocalDateTime auditTime;  // 审核时间
}
