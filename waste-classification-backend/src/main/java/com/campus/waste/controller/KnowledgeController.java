package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.entity.KnowledgeContent;
import com.campus.waste.entity.User;
import com.campus.waste.repository.UserRepository;
import com.campus.waste.service.FileService;
import com.campus.waste.service.KnowledgeService;
import com.campus.waste.util.JwtUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识内容控制器
 */
@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final FileService fileService;

    public KnowledgeController(KnowledgeService knowledgeService, JwtUtil jwtUtil,
                              UserRepository userRepository, FileService fileService) {
        this.knowledgeService = knowledgeService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.fileService = fileService;
    }

    /**
     * 获取内容列表（分页，用户端）
     */
    @GetMapping("/contents")
    public Result<Map<String, Object>> getContents(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "keyword", required = false) String keyword) {
        
        System.out.println("=== 开始获取知识内容列表 ===");
        
        try {
            // 使用 Repository 直接查询已发布的内容
            Page<KnowledgeContent> pageResult = knowledgeService.getPublishedContents(page - 1, limit);
            
            List<KnowledgeContent> allContents = pageResult.getContent();
            
            // 如果有分类筛选，重新获取所有已发布内容并在内存中筛选
            if (category != null && !category.isEmpty()) {
                List<KnowledgeContent> allPublished = knowledgeService.getAllContents();
                allContents = allPublished.stream()
                    .filter(KnowledgeContent::getPublished)
                    .filter(c -> category.equals(c.getCategory()))
                    .toList();
            }
            
            // 如果有关键词筛选
            if (keyword != null && !keyword.isEmpty()) {
                List<KnowledgeContent> allPublished = knowledgeService.getAllContents();
                allContents = allPublished.stream()
                    .filter(KnowledgeContent::getPublished)
                    .filter(c -> c.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                    .toList();
            }
            
            // 手动构建返回数据
            List<Map<String, Object>> contentsList = allContents.stream().map(content -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", content.getId());
                map.put("title", content.getTitle());
                map.put("category", content.getCategory());
                map.put("contentType", content.getContentType());
                map.put("content", content.getContent());
                map.put("coverImage", content.getCoverImage());
                map.put("summary", content.getSummary());
                map.put("viewCount", content.getViewCount());
                map.put("published", content.getPublished());
                map.put("createTime", content.getCreateTime());
                map.put("updateTime", content.getUpdateTime());
                return map;
            }).toList();
            
            Map<String, Object> result = new HashMap<>();
            result.put("contents", contentsList);
            result.put("total", (int) pageResult.getTotalElements());
            
            System.out.println("=== 知识内容列表获取成功，数量：" + contentsList.size() + " ===");
            return Result.success(result);
            
        } catch (Exception e) {
            System.err.println("=== 知识内容列表获取失败 ===");
            e.printStackTrace();
            return Result.error("系统错误：" + e.getMessage());
        }
    }

    /**
     * 管理员获取所有内容
     */
    @GetMapping("/admin/contents")
    public Result<List<KnowledgeContent>> getAllContents() {
        try {
            List<KnowledgeContent> contents = knowledgeService.getAllContents();
            contents.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
            return Result.success(contents);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按分类获取内容
     */
    @GetMapping("/category/{category}")
    public Result<Page<KnowledgeContent>> getByCategory(
            @PathVariable String category,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Page<KnowledgeContent> contents = knowledgeService.getContentsByCategory(category, page, size);
            return Result.success(contents);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索内容
     */
    @GetMapping("/search")
    public Result<Page<KnowledgeContent>> search(
            @RequestParam("keyword") String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Page<KnowledgeContent> contents = knowledgeService.searchContents(keyword, page, size);
            return Result.success(contents);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取内容详情
     */
    @GetMapping("/{id}")
    public Result<KnowledgeContent> getContent(@PathVariable Long id) {
        try {
            KnowledgeContent content = knowledgeService.getContentById(id);
            // 增加阅读量
            knowledgeService.incrementViewCount(id);
            return Result.success(content);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员发布内容
     */
    @PostMapping("/admin/content")
    public Result<KnowledgeContent> publishContent(
            @RequestHeader("Authorization") String authorization,
            @RequestBody KnowledgeContent content) {
        try {
            Long userId = getUserIdFromToken(authorization);
            if (!isAdmin(userId)) {
                return Result.error("无权限操作");
            }

            System.out.println("=== 接收到的内容数据 ===");
            System.out.println("标题：" + content.getTitle());
            System.out.println("分类：" + content.getCategory());
            System.out.println("封面图片：" + content.getCoverImage());
            System.out.println("内容：" + content.getContent());

            KnowledgeContent savedContent = knowledgeService.saveContent(content);
            return Result.success(savedContent);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员删除内容
     */
    @DeleteMapping("/admin/content/{id}")
    public Result<?> deleteContent(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        try {
            Long userId = getUserIdFromToken(authorization);
            if (!isAdmin(userId)) {
                return Result.error("无权限操作");
            }
            
            knowledgeService.deleteContent(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员上传封面图片
     */
    @PostMapping("/admin/upload/cover")
    public Result<Map<String, String>> uploadCover(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("file") MultipartFile file) {
        try {
            Long userId = getUserIdFromToken(authorization);
            if (!isAdmin(userId)) {
                return Result.error("无权限操作");
            }

            if (file.isEmpty()) {
                return Result.error("请选择要上传的图片");
            }

            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("请上传图片文件");
            }

            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("图片大小不能超过 5MB");
            }

            String imageUrl = fileService.uploadFile(file, "knowledge");

            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
            result.put("filename", file.getOriginalFilename());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 管理员上传视频
     */
    @PostMapping("/admin/upload/video")
    public Result<Map<String, String>> uploadVideo(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("file") MultipartFile file) {
        try {
            Long userId = getUserIdFromToken(authorization);
            if (!isAdmin(userId)) {
                return Result.error("无权限操作");
            }

            if (file.isEmpty()) {
                return Result.error("请选择要上传的视频");
            }

            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("video/")) {
                return Result.error("请上传视频文件");
            }

            if (file.getSize() > 50 * 1024 * 1024) {
                return Result.error("视频大小不能超过 50MB");
            }

            String videoUrl = fileService.uploadFile(file, "video");

            Map<String, String> result = new HashMap<>();
            result.put("url", videoUrl);
            result.put("filename", file.getOriginalFilename());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 检查是否为管理员
     */
    private boolean isAdmin(Long userId) {
        try {
            var user = userRepository.findById(userId).orElse(null);
            return user != null && "ADMIN".equals(user.getRole());
        } catch (Exception e) {
            return false;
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
