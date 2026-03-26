package com.campus.waste.service;

import com.campus.waste.entity.User;
import com.campus.waste.repository.UserRepository;
import com.campus.waste.util.JwtUtil;
import com.campus.waste.util.PasswordEncoder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务
 */
@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    
    public UserService(UserRepository userRepository, 
                      PasswordEncoder passwordEncoder,
                      JwtUtil jwtUtil,
                      RedisTemplate<String, Object> redisTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
    }
    
    /**
     * 用户登录
     */
    @Transactional
    public Map<String, Object> login(String studentId, String password) {
        User user = userRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (!user.getEnabled()) {
            throw new RuntimeException("账号已被禁用");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);
        
        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getStudentId(), user.getRole());
        
        // 将用户信息缓存到 Redis（1 小时）
        cacheUserInfo(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", userToMap(user));
        
        return result;
    }
    
    /**
     * 用户注册
     */
    @Transactional
    public User register(String studentId, String name, String password, String className, String role) {
        if (userRepository.existsByStudentId(studentId)) {
            throw new RuntimeException("学号已存在");
        }

        User user = new User();
        user.setStudentId(studentId);
        user.setName(name);
        user.setPassword(passwordEncoder.encode(password));
        user.setClassName(className);
        user.setPoints(0);
        user.setRole(role != null ? role : "STUDENT");
        user.setEnabled(true);

        return userRepository.save(user);
    }
    
    /**
     * 根据 ID 获取用户
     */
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
    
    /**
     * 根据学号获取用户
     */
    @Transactional(readOnly = true)
    public User getUserByStudentId(String studentId) {
        return userRepository.findByStudentId(studentId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    /**
     * 获取用户积分
     */
    @Transactional(readOnly = true)
    public int getUserPoints(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getPoints();
    }
    
    /**
     * 更新用户积分
     */
    @Transactional
    public void updatePoints(Long userId, Integer points) {
        User user = getUserById(userId);
        user.setPoints(user.getPoints() + points);
        userRepository.save(user);
        
        // 更新 Redis 缓存
        cacheUserInfo(user);
    }
    
    /**
     * 缓存用户信息到 Redis
     */
    private void cacheUserInfo(User user) {
        String key = "user:" + user.getId();
        redisTemplate.opsForValue().set(key, userToMap(user), 1, TimeUnit.HOURS);
    }
    
    /**
     * 将 User 转换为 Map
     */
    private Map<String, Object> userToMap(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("studentId", user.getStudentId());
        map.put("username", user.getStudentId()); // 兼容前端
        map.put("name", user.getName());
        map.put("className", user.getClassName());
        map.put("points", user.getPoints());
        map.put("role", user.getRole());
        return map;
    }

    /**
     * 获取所有用户（分页，支持搜索）
     */
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(String keyword, String className, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));

        // 同时支持 keyword 和 className 筛选
        if (keyword != null && !keyword.trim().isEmpty() && className != null && !className.trim().isEmpty()) {
            return userRepository.findByStudentIdContainingOrNameContainingAndClassNameContaining(keyword, keyword, className, pageable);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            return userRepository.findByStudentIdContainingOrNameContaining(keyword, keyword, pageable);
        } else if (className != null && !className.trim().isEmpty()) {
            return userRepository.findByClassNameContaining(className, pageable);
        } else {
            return userRepository.findAll(pageable);
        }
    }

    /**
     * 切换用户状态（禁用/启用）
     */
    @Transactional
    public void toggleUserStatus(Long userId) {
        User user = getUserById(userId);
        user.setEnabled(!user.getEnabled());
        userRepository.save(user);
    }

    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public void updateUser(Long userId, String name, String className, String role, String password) {
        User user = getUserById(userId);
        if (name != null) {
            user.setName(name);
        }
        if (className != null) {
            user.setClassName(className);
        }
        if (role != null) {
            user.setRole(role);
        }
        if (password != null && !password.trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        userRepository.save(user);
    }

    /**
     * 保存用户
     */
    @Transactional
    public void saveUser(User user) {
        userRepository.save(user);
    }
}
