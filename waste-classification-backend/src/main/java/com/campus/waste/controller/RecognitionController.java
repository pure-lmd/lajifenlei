package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.entity.RecognitionRecord;
import com.campus.waste.service.RecognitionService;
import com.campus.waste.util.JwtUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 垃圾识别控制器
 */
@RestController
@RequestMapping("/recognition")
public class RecognitionController {

    private final RecognitionService recognitionService;
    private final JwtUtil jwtUtil;

    public RecognitionController(RecognitionService recognitionService, JwtUtil jwtUtil) {
        this.recognitionService = recognitionService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 识别垃圾图片
     */
    @PostMapping("/upload")
    public Result<?> recognize(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("请选择要上传的图片");
            }

            // 验证文件格式和大小
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("请上传图片文件");
            }

            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("图片大小不能超过 5MB");
            }

            Long userId = getUserIdFromToken(authorization);
            RecognitionRecord record = recognitionService.recognize(userId, file);
            
            // 构建返回结果，包含额外字段
            return Result.success(new RecognitionResponse(
                record.getImageUrl(),
                record.getWasteType(),
                record.getSuggestion(),
                record.getNote(),
                record.getSuccess(),
                85, // 置信度（模拟值，可从百度 AI 返回）
                2   // 积分（模拟值，可从百度 AI 返回）
            ));
        } catch (Exception e) {
            return Result.error("识别失败：" + e.getMessage());
        }
    }

    /**
     * 识别响应
     */
    public static class RecognitionResponse {
        private String imageUrl;
        private String wasteType;
        private String suggestion;
        private String note;
        private Boolean success;
        private Integer confidence;
        private Integer pointsEarned;

        public RecognitionResponse(String imageUrl, String wasteType, String suggestion, 
                                   String note, Boolean success, Integer confidence, Integer pointsEarned) {
            this.imageUrl = imageUrl;
            this.wasteType = wasteType;
            this.suggestion = suggestion;
            this.note = note;
            this.success = success;
            this.confidence = confidence;
            this.pointsEarned = pointsEarned;
        }

        public String getImageUrl() { return imageUrl; }
        public String getWasteType() { return wasteType; }
        public String getSuggestion() { return suggestion; }
        public String getNote() { return note; }
        public Boolean getSuccess() { return success; }
        public Integer getConfidence() { return confidence; }
        public Integer getPointsEarned() { return pointsEarned; }
    }

    /**
     * 获取用户的识别记录（分页，支持筛选）
     */
    @GetMapping("/records")
    public Result<Page<RecognitionRecordDTO>> getRecords(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "timeRange", required = false) Integer timeRange) {
        try {
            Long userId = getUserIdFromToken(authorization);
            
            // 调用带筛选条件的服务方法
            Page<RecognitionRecord> recordsPage = recognitionService.getUserRecords(userId, page, size, type, timeRange);

            // 转换为 DTO
            Page<RecognitionRecordDTO> dtoPage = recordsPage.map(record ->
                new RecognitionRecordDTO(
                    record.getId(),
                    record.getUser().getStudentId(),
                    record.getUser().getName(),
                    record.getImageUrl(),
                    record.getWasteType(),
                    record.getSuggestion(),
                    record.getNote(),
                    record.getSuccess(),
                    2, // 积分（固定值，或从积分记录中获取）
                    record.getRecognitionTime()
                )
            );

            return Result.success(dtoPage);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 识别记录 DTO
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class RecognitionRecordDTO {
        private Long id;
        private String studentId;  // 学号
        private String name;       // 姓名
        private String imageUrl;
        private String type;  // 垃圾类型
        private String suggestion;  // 投放建议
        private String note;  // 注意事项
        private Boolean success;
        private Integer pointsEarned;
        private LocalDateTime recognitionTime;
    }

    /**
     * 获取最近 7 天的识别记录
     */
    @GetMapping("/records/recent")
    public Result<Page<RecognitionRecord>> getRecentRecords(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Long userId = getUserIdFromToken(authorization);
            Page<RecognitionRecord> records = recognitionService.getRecentRecords(userId, page, size);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员查看所有识别记录
     */
    @GetMapping("/records/all")
    public Result<Page<RecognitionRecordDTO>> getAllRecords(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Page<RecognitionRecord> recordsPage = recognitionService.getAllRecords(page, size);
            
            // 转换为 DTO，包含用户信息
            Page<RecognitionRecordDTO> dtoPage = recordsPage.map(record -> 
                new RecognitionRecordDTO(
                    record.getId(),
                    record.getUser().getStudentId(),
                    record.getUser().getName(),
                    record.getImageUrl(),
                    record.getWasteType(),
                    record.getSuggestion(),
                    record.getNote(),
                    record.getSuccess(),
                    2,
                    record.getRecognitionTime()
                )
            );
            
            return Result.success(dtoPage);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除识别记录
     */
    @DeleteMapping("/record/{id}")
    public Result<?> deleteRecord(@RequestHeader("Authorization") String authorization,
                                   @PathVariable Long id) {
        try {
            Long userId = getUserIdFromToken(authorization);
            recognitionService.deleteRecord(id, userId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户识别统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getRecognitionStats(@RequestHeader("Authorization") String authorization) {
        try {
            Long userId = getUserIdFromToken(authorization);
            
            Map<String, Object> stats = new HashMap<>();
            // 获取识别次数
            long count = recognitionService.getUserRecordsAll(userId).size();
            stats.put("recognitionCount", count);
            
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 从 Token 中获取用户 ID
     */
    private Long getUserIdFromToken(String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            return jwtUtil.getUserIdFromToken(token);
        }
        throw new RuntimeException("未登录");
    }
}
