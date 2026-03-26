package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {
    
    private final UserService userService;
    
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        try {
            // 兼容前端 username 和 studentId 两种字段名
            String studentId = request.get("username") != null ? request.get("username") : request.get("studentId");
            String password = request.get("password");
            
            if (studentId == null || password == null) {
                return Result.error("学号和密码不能为空");
            }
            
            Map<String, Object> result = userService.login(studentId, password);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> request) {
        try {
            // 兼容前端 username 和 studentId 两种字段名
            String studentId = request.get("username") != null ? request.get("username") : request.get("studentId");
            String name = request.get("name");
            String password = request.get("password");
            String className = request.get("className");
            String role = request.get("role");

            if (studentId == null || name == null || password == null) {
                return Result.error("必填信息不能为空");
            }

            // 空字符串转换为 null
            if (className != null && className.trim().isEmpty()) {
                className = null;
            }

            userService.register(studentId, name, password, className, role);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
