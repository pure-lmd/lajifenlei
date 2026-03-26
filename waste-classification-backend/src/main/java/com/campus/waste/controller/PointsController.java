package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.entity.PointsRecord;
import com.campus.waste.service.PointsService;
import com.campus.waste.service.UserService;
import com.campus.waste.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 积分控制器
 */
@RestController
@RequestMapping("/points")
public class PointsController {

    private final PointsService pointsService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @Value("${system.check-in-points}")
    private Integer checkInPoints;

    public PointsController(PointsService pointsService, UserService userService, JwtUtil jwtUtil) {
        this.pointsService = pointsService;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 每日打卡
     */
    @PostMapping("/checkin")
    public Result<Map<String, Object>> checkIn(@RequestHeader("Authorization") String authorization) {
        try {
            Long userId = getUserIdFromToken(authorization);
            boolean success = pointsService.checkIn(userId, checkInPoints);
            
            if (success) {
                Map<String, Object> result = new HashMap<>();
                result.put("points", checkInPoints);
                result.put("message", "打卡成功");
                return Result.success(result);
            } else {
                return Result.error("今日已打卡");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取积分余额
     */
    @GetMapping("/balance")
    public Result<Integer> getBalance(@RequestHeader("Authorization") String authorization) {
        try {
            Long userId = getUserIdFromToken(authorization);
            var user = userService.getUserById(userId);
            return Result.success(user.getPoints());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取积分明细
     */
    @GetMapping("/records")
    public Result<Map<String, Object>> getRecords(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "type", required = false) String type) {
        try {
            Long userId = getUserIdFromToken(authorization);
            Page<PointsRecord> recordsPage;
            
            if (type != null && !type.isEmpty()) {
                recordsPage = pointsService.getUserRecordsByType(userId, type, page - 1, limit);
            } else {
                recordsPage = pointsService.getUserRecords(userId, page - 1, limit);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("records", recordsPage.getContent());
            result.put("total", recordsPage.getTotalElements());
            result.put("page", page);
            result.put("limit", limit);

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取答题题目
     */
    @GetMapping("/quiz")
    public Result<List<Map<String, Object>>> getQuiz(@RequestParam(value = "limit", defaultValue = "5") int limit) {
        // 这里返回 Mock 数据，实际应该从题库中获取
        List<Map<String, Object>> questions = List.of(
            createQuestion(1L, "以下哪种垃圾属于可回收物？", "A. 废纸 B. 果皮 C. 电池", "A"),
            createQuestion(2L, "以下哪种垃圾属于有害垃圾？", "A. 塑料瓶 B. 废电池 C. 剩菜", "B"),
            createQuestion(3L, "厨余垃圾应该投放到哪种颜色的垃圾桶？", "A. 蓝色 B. 绿色 C. 红色", "B"),
            createQuestion(4L, "以下哪种垃圾属于其他垃圾？", "A. 废纸 B. 烟头 C. 玻璃", "B"),
            createQuestion(5L, "可回收物应该保持什么状态？", "A. 脏污 B. 清洁干燥 C. 随意丢弃", "B")
        );
        
        // 根据 limit 返回指定数量的题目
        int end = Math.min(limit, questions.size());
        return Result.success(questions.subList(0, end));
    }

    /**
     * 提交答题答案
     */
    @PostMapping("/quiz/submit")
    public Result<Map<String, Object>> submitQuiz(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Object> data) {
        try {
            Long userId = getUserIdFromToken(authorization);
            List<Map<String, Object>> answers = (List<Map<String, Object>>) data.get("answers");
            
            int correctCount = 0;
            int totalPoints = 0;
            
            // 简单的评分逻辑（实际应该根据题库判断）
            if (answers != null) {
                correctCount = answers.size(); // 简化处理，假设都答对
                totalPoints = correctCount * 5; // 每题 5 分
                pointsService.addPoints(userId, totalPoints, "QUIZ", "答题积分");
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("correctCount", correctCount);
            result.put("total", answers != null ? answers.size() : 0);
            result.put("points", totalPoints);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户积分统计（连续打卡天数等）
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserStats(@RequestHeader("Authorization") String authorization) {
        try {
            Long userId = getUserIdFromToken(authorization);

            Map<String, Object> stats = new HashMap<>();

            // 获取连续打卡天数
            int checkInDays = pointsService.getConsecutiveCheckInDays(userId);
            stats.put("checkInDays", checkInDays);

            // 获取当前积分
            int balance = userService.getUserPoints(userId);
            stats.put("balance", balance);

            // 获取所有积分记录
            List<PointsRecord> allRecords = pointsService.getUserRecordsAll(userId);
            
            // 计算累计获得和累计消耗
            int totalGained = allRecords.stream()
                .filter(r -> r.getPoints() > 0)
                .mapToInt(PointsRecord::getPoints)
                .sum();
            int totalSpent = Math.abs(allRecords.stream()
                .filter(r -> r.getPoints() < 0)
                .mapToInt(PointsRecord::getPoints)
                .sum());
            
            stats.put("totalGained", totalGained);
            stats.put("totalSpent", totalSpent);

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

    /**
     * 创建题目数据
     */
    private Map<String, Object> createQuestion(Long id, String title, String options, String answer) {
        Map<String, Object> question = new HashMap<>();
        question.put("id", id);
        question.put("title", title);
        question.put("options", options);
        question.put("answer", answer);
        return question;
    }
}
