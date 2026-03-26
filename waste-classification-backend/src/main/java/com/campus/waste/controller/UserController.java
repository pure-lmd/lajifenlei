package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.entity.User;
import com.campus.waste.service.UserService;
import com.campus.waste.util.JwtUtil;
import com.campus.waste.util.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrentUser(@RequestHeader("Authorization") String authorization) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userService.getUserById(userId);

            Map<String, Object> result = new HashMap<>();
            result.put("id", user.getId());
            result.put("username", user.getStudentId());
            result.put("name", user.getName());
            result.put("className", user.getClassName());
            result.put("role", user.getRole());
            result.put("points", user.getPoints());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<?> updateUserInfo(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, String> request) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userService.getUserById(userId);

            // 更新允许修改的字段
            String name = request.get("name");
            String className = request.get("className");

            if (name != null && !name.trim().isEmpty()) {
                user.setName(name.trim());
            }
            if (className != null) {
                user.setClassName(className.trim().isEmpty() ? null : className.trim());
            }

            userService.saveUser(user);

            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public Result<?> changePassword(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, String> request) {
        try {
            Long userId = getUserIdFromToken(authorization);
            User user = userService.getUserById(userId);

            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");

            if (oldPassword == null || newPassword == null) {
                return Result.error("密码不能为空");
            }

            // 验证原密码
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                return Result.error("原密码错误");
            }

            // 更新密码
            user.setPassword(passwordEncoder.encode(newPassword));
            userService.saveUser(user);

            return Result.success();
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
