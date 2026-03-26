package com.campus.waste.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 知识内容实体类（文章/视频）
 */
@Data
@Entity
@Table(name = "knowledge_content")
public class KnowledgeContent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;  // 标题
    
    @Column(nullable = false, length = 50)
    private String category;  // 分类：可回收物、厨余垃圾、有害垃圾、其他垃圾
    
    @Column(nullable = false, length = 20)
    private String contentType;  // 类型：ARTICLE-文章，VIDEO-视频
    
    @Column(columnDefinition = "TEXT")
    private String content;  // 内容（文章详情或视频链接）
    
    @Column(length = 500)
    private String coverImage;  // 封面图片 URL
    
    @Column(length = 500)
    private String summary;  // 简介
    
    @Column(nullable = false)
    private Integer viewCount = 0;  // 阅读量/播放量
    
    @Column(nullable = false)
    private Boolean published = false;  // 是否发布
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createTime;  // 创建时间
    
    private LocalDateTime updateTime;  // 更新时间
}
