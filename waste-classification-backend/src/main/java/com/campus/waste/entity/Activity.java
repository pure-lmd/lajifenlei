package com.campus.waste.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 活动实体类
 */
@Data
@Entity
@Table(name = "activity")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;  // 活动标题

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(nullable = false)
    private LocalDateTime activityTime;  // 活动时间

    @Column(length = 200)
    private String location;  // 活动地点

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;  // 活动内容

    @Column(length = 500)
    private String posterImage;  // 海报图片 URL

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(nullable = false)
    private LocalDateTime registrationDeadline;  // 报名截止时间

    @Column(nullable = false)
    private Integer maxParticipants = 0;  // 参与人数限制（0 表示无限制）

    @Column(nullable = false)
    private String status;  // 状态：NOT_STARTED-未开始，ONGOING-进行中，FINISHED-已结束，CANCELLED-已取消

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createTime;  // 创建时间

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;  // 更新时间

    // ==================== 前端字段别名 ====================
    // 使用 @JsonProperty 注解将 Java 字段映射为前端期望的字段名

    @JsonProperty("time")
    public String getTimeAlias() {
        return activityTime != null ? activityTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null;
    }

    @JsonProperty("description")
    public String getDescriptionAlias() {
        return content;
    }

    @JsonProperty("organizer")
    public String getOrganizerAlias() {
        return "系统管理员"; // 默认组织者
    }

    @JsonProperty("registrationDeadline")
    public String getRegistrationDeadlineAlias() {
        return registrationDeadline != null ? registrationDeadline.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null;
    }
}
