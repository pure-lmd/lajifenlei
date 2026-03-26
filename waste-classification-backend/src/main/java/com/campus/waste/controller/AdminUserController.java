package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.entity.User;
import com.campus.waste.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员用户控制器
 */
@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取用户列表（分页）
     */
    @GetMapping
    public Result<Map<String, Object>> getUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "className", required = false) String className,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        try {
            Page<User> userPage = userService.getAllUsers(keyword, className, page - 1, limit);
            
            Map<String, Object> result = new HashMap<>();
            result.put("users", userPage.getContent());
            result.put("total", userPage.getTotalElements());
            result.put("page", page);
            result.put("limit", limit);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 禁用/启用用户
     */
    @PostMapping("/{id}/toggle-status")
    public Result<?> toggleUserStatus(@PathVariable Long id) {
        try {
            userService.toggleUserStatus(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<User> getUser(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public Result<?> updateUser(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            String className = request.get("className");
            String role = request.get("role");
            String password = request.get("password");

            userService.updateUser(id, name, className, role, password);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<?> createUser(@RequestBody Map<String, String> request) {
        try {
            String studentId = request.get("studentId");
            String name = request.get("name");
            String password = request.get("password");
            String className = request.get("className");
            String role = request.get("role");

            if (studentId == null || name == null || password == null) {
                return Result.error("必填信息不能为空");
            }

            userService.register(studentId, name, password, className, role);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
