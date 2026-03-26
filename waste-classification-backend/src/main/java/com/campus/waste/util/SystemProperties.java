package com.campus.waste.util;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 系统配置属性类
 */
@Data
@Component
@ConfigurationProperties(prefix = "system")
public class SystemProperties {
    
    private Integer checkInPoints = 10;        // 每日打卡积分
    private Integer quizPoints = 5;            // 答题积分
    private Integer aiRecognitionPoints = 2;   // AI 识别积分
    private Integer maxUploadSize = 5;         // 最大上传大小 (MB)
}
