package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.entity.Activity;
import com.campus.waste.entity.ActivityRegistration;
import com.campus.waste.entity.User;
import com.campus.waste.repository.UserRepository;
import com.campus.waste.service.ActivityService;
import com.campus.waste.service.FileService;
import com.campus.waste.util.JwtUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动控制器
 */
@RestController
@RequestMapping("/activity")
public class ActivityController {

    private final ActivityService activityService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final FileService fileService;

    public ActivityController(ActivityService activityService, JwtUtil jwtUtil, 
                              UserRepository userRepository, FileService fileService) {
        this.activityService = activityService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.fileService = fileService;
    }
    
    /**
     * 获取所有活动（分页）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getActivities(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "status", required = false) String status) {

        System.out.println("=== 开始获取活动列表，status=" + status + " ===");
        
        try {
            List<Activity> activities = activityService.getAllActivities();
            System.out.println("获取到活动数量：" + activities.size());

            // 按状态筛选
            if (status != null && !status.isEmpty()) {
                String dbStatus = convertStatusToDbFormat(status);
                System.out.println("筛选状态：" + status + " -> " + dbStatus);
                List<Activity> filtered = new java.util.ArrayList<>();
                for (Activity a : activities) {
                    System.out.println("活动状态：" + a.getStatus() + ", 匹配：" + dbStatus.equals(a.getStatus()));
                    if (dbStatus.equals(a.getStatus())) {
                        filtered.add(a);
                    }
                }
                activities = filtered;
                System.out.println("筛选后活动数量：" + activities.size());
            }

            // 排序：按活动时间倒序 (添加 null 检查)
            activities.sort((a1, a2) -> {
                if (a1.getActivityTime() == null) return 1;
                if (a2.getActivityTime() == null) return -1;
                return a2.getActivityTime().compareTo(a1.getActivityTime());
            });
            System.out.println("排序完成");

            // 分页
            int total = activities.size();
            int fromIndex = (page - 1) * limit;
            int toIndex = Math.min(fromIndex + limit, total);
            List<Activity> pageData = fromIndex < total ? activities.subList(fromIndex, toIndex) : List.of();
            System.out.println("分页后活动数量：" + pageData.size());

            // 为每个活动添加报名人数
            List<Map<String, Object>> activitiesWithCount;
            if (pageData.isEmpty()) {
                activitiesWithCount = List.of();
                System.out.println("无活动数据");
            } else {
                System.out.println("开始构建活动数据...");
                activitiesWithCount = pageData.stream().map(activity -> {
                    Map<String, Object> activityMap = new HashMap<>();
                    activityMap.put("id", activity.getId());
                    activityMap.put("title", activity.getTitle());
                    activityMap.put("activityTime", activity.getActivityTime());
                    activityMap.put("location", activity.getLocation());
                    activityMap.put("content", activity.getContent());
                    activityMap.put("posterImage", activity.getPosterImage());
                    activityMap.put("registrationDeadline", activity.getRegistrationDeadline());
                    activityMap.put("maxParticipants", activity.getMaxParticipants());
                    activityMap.put("status", activity.getStatus());
                    activityMap.put("createTime", activity.getCreateTime());
                    activityMap.put("updateTime", activity.getUpdateTime());
                    activityMap.put("time", activity.getActivityTime() != null ? activity.getActivityTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : null);
                    activityMap.put("description", activity.getContent());
                    activityMap.put("organizer", "系统管理员");
                    activityMap.put("registrationDeadlineStr", activity.getRegistrationDeadline() != null ? activity.getRegistrationDeadline().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
                    try {
                        long count = activityService.getRegistrationCount(activity.getId());
                        System.out.println("活动 " + activity.getId() + " 报名人数：" + count);
                        activityMap.put("registeredCount", (int) count);
                    } catch (Exception e) {
                        System.err.println("获取活动 " + activity.getId() + " 报名人数失败：" + e.getMessage());
                        e.printStackTrace();
                        activityMap.put("registeredCount", 0);
                    }
                    return activityMap;
                }).toList();
            }

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("activities", activitiesWithCount);
            result.put("total", total);

            System.out.println("=== 活动列表获取成功 ===");
            return Result.success(result);
        } catch (Throwable t) {
            System.err.println("=== 活动列表获取失败 ===");
            t.printStackTrace();
            return Result.error("系统错误：" + (t.getMessage() != null ? t.getMessage() : "未知错误"));
        }
    }

    /**
     * 转换状态格式（前端到数据库）
     */
    private String convertStatusToDbFormat(String status) {
        switch (status) {
            case "not_started": return "NOT_STARTED";
            case "ongoing": return "ONGOING";
            case "ended": return "FINISHED";
            case "active": return "ONGOING"; // active 视为 ongoing
            default: return status;
        }
    }
    
    /**
     * 获取可报名的活动
     */
    @GetMapping("/available")
    public Result<List<Activity>> getAvailableActivities() {
        try {
            List<Activity> activities = activityService.getAvailableActivities();
            return Result.success(activities);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取活动详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getActivity(@PathVariable Long id) {
        try {
            Activity activity = activityService.getActivityById(id);
            
            // 构建返回结果，添加额外字段
            Map<String, Object> result = new HashMap<>();
            result.put("id", activity.getId());
            result.put("title", activity.getTitle());
            result.put("activityTime", activity.getActivityTime());
            result.put("location", activity.getLocation());
            result.put("content", activity.getContent());
            result.put("posterImage", activity.getPosterImage());
            result.put("registrationDeadline", activity.getRegistrationDeadline());
            result.put("maxParticipants", activity.getMaxParticipants());
            result.put("status", activity.getStatus());
            result.put("createTime", activity.getCreateTime());
            result.put("updateTime", activity.getUpdateTime());
            result.put("time", activity.getTimeAlias());
            result.put("description", activity.getDescriptionAlias());
            result.put("organizer", activity.getOrganizerAlias());
            result.put("registrationDeadlineStr", activity.getRegistrationDeadlineAlias());
            result.put("registeredCount", (int) activityService.getRegistrationCount(id));
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 报名参加活动
     */
    @PostMapping("/register")
    public Result<ActivityRegistration> register(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Long> request) {
        try {
            Long userId = getUserIdFromToken(authorization);
            Long activityId = request.get("activityId");

            ActivityRegistration registration = activityService.registerActivity(userId, activityId);
            return Result.success(registration);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消报名
     */
    @PostMapping("/cancel")
    public Result<?> cancelRegistration(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Long> request) {
        try {
            Long userId = getUserIdFromToken(authorization);
            Long activityId = request.get("activityId");

            activityService.cancelRegistration(userId, activityId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户的报名记录
     */
    @GetMapping("/registrations")
    public Result<List<ActivityRegistration>> getRegistrations(
            @RequestHeader("Authorization") String authorization) {
        try {
            Long userId = getUserIdFromToken(authorization);
            List<ActivityRegistration> registrations = activityService.getUserRegistrations(userId);
            return Result.success(registrations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取活动的报名名单
     */
    @GetMapping("/registrations/list")
    public Result<List<Map<String, Object>>> getRegistrationList(@RequestParam("activityId") Long activityId) {
        try {
            List<ActivityRegistration> registrations = activityService.getActivityRegistrations(activityId);
            
            // 手动构建返回数据，避免 Hibernate 代理序列化问题
            List<Map<String, Object>> result = registrations.stream().map(reg -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", reg.getId());
                map.put("status", reg.getStatus());
                map.put("registrationTime", reg.getRegistrationTime());
                
                // 用户信息
                User user = reg.getUser();
                map.put("userId", user.getId());
                map.put("studentId", user.getStudentId());
                map.put("username", user.getName());
                map.put("className", user.getClassName());
                
                return map;
            }).toList();
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 发布活动（管理员）
     */
    @PostMapping("/admin/publish")
    public Result<Activity> publishActivity(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Activity activity) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            if (!"ADMIN".equals(user.getRole())) {
                return Result.error("无权限操作");
            }

            // 设置默认状态
            if (activity.getStatus() == null) {
                activity.setStatus("NOT_STARTED");
            }
            
            Activity savedActivity = activityService.saveActivity(activity);
            return Result.success(savedActivity);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 编辑活动（管理员）
     */
    @PutMapping("/admin/update")
    public Result<Activity> updateActivity(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Activity activity) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            if (!"ADMIN".equals(user.getRole())) {
                return Result.error("无权限操作");
            }

            if (activity.getId() == null) {
                return Result.error("活动 ID 不能为空");
            }

            Activity existingActivity = activityService.getActivityById(activity.getId());
            
            // 更新字段
            existingActivity.setTitle(activity.getTitle());
            existingActivity.setActivityTime(activity.getActivityTime());
            existingActivity.setLocation(activity.getLocation());
            existingActivity.setContent(activity.getContent());
            existingActivity.setPosterImage(activity.getPosterImage());
            existingActivity.setRegistrationDeadline(activity.getRegistrationDeadline());
            existingActivity.setMaxParticipants(activity.getMaxParticipants());
            if (activity.getStatus() != null) {
                existingActivity.setStatus(activity.getStatus());
            }
            existingActivity.setUpdateTime(LocalDateTime.now());

            Activity updatedActivity = activityService.saveActivity(existingActivity);
            return Result.success(updatedActivity);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除活动（管理员）
     */
    @DeleteMapping("/admin/delete/{id}")
    public Result<?> deleteActivity(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            if (!"ADMIN".equals(user.getRole())) {
                return Result.error("无权限操作");
            }

            activityService.deleteActivity(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新活动状态（管理员）
     */
    @PutMapping("/admin/status")
    public Result<?> updateStatus(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Object> request) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            if (!"ADMIN".equals(user.getRole())) {
                return Result.error("无权限操作");
            }

            Long id = Long.valueOf(request.get("id").toString());
            String status = (String) request.get("status");
            
            activityService.updateActivityStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传活动海报图片（管理员）
     */
    @PostMapping("/admin/upload/image")
    public Result<Map<String, String>> uploadImage(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("file") MultipartFile file) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            if (!"ADMIN".equals(user.getRole())) {
                return Result.error("无权限操作");
            }

            if (file.isEmpty()) {
                return Result.error("请选择要上传的图片");
            }

            // 验证文件格式
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("请上传图片文件");
            }

            // 验证文件大小（5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("图片大小不能超过 5MB");
            }

            // 上传文件
            String imageUrl = fileService.uploadFile(file, "activity");

            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("filename", file.getOriginalFilename());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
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
