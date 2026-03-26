package com.campus.waste.controller;

import com.campus.waste.dto.Result;
import com.campus.waste.entity.ExchangeOrder;
import com.campus.waste.entity.PointsProduct;
import com.campus.waste.entity.User;
import com.campus.waste.repository.UserRepository;
import com.campus.waste.service.FileService;
import com.campus.waste.service.MallService;
import com.campus.waste.service.PointsService;
import com.campus.waste.util.JwtUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 积分商城控制器
 */
@RestController
@RequestMapping("/mall")
public class MallController {

    private final MallService mallService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final FileService fileService;
    private final PointsService pointsService;

    public MallController(MallService mallService, JwtUtil jwtUtil,
                         UserRepository userRepository, FileService fileService,
                         PointsService pointsService) {
        this.mallService = mallService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.fileService = fileService;
        this.pointsService = pointsService;
    }

    /**
     * 获取商品列表
     */
    @GetMapping("/products")
    public Result<List<PointsProduct>> getProducts() {
        try {
            List<PointsProduct> products = mallService.getAvailableProducts();
            return Result.success(products);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取商品详情
     */
    @GetMapping("/products/{id}")
    public Result<PointsProduct> getProduct(@PathVariable Long id) {
        try {
            PointsProduct product = mallService.getProductById(id);
            return Result.success(product);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 兑换商品
     */
    @PostMapping("/exchange")
    public Result<ExchangeOrder> exchange(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Long> request) {
        try {
            Long userId = getUserIdFromToken(authorization);
            Long productId = request.get("productId");

            ExchangeOrder order = mallService.exchangeProduct(userId, productId);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户订单列表
     */
    @GetMapping("/orders")
    public Result<List<ExchangeOrder>> getOrders(
            @RequestHeader("Authorization") String authorization) {
        try {
            Long userId = getUserIdFromToken(authorization);
            List<ExchangeOrder> orders = mallService.getUserOrders(userId);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员审核订单
     */
    @PostMapping("/orders/audit")
    public Result<?> auditOrder(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = (Long) request.get("orderId");
            Boolean approved = (Boolean) request.get("approved");
            String remark = (String) request.get("remark");

            mallService.auditOrder(orderId, approved, remark);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员发放订单
     */
    @PostMapping("/orders/deliver")
    public Result<?> deliverOrder(@RequestBody Map<String, Long> request) {
        try {
            Long orderId = request.get("orderId");
            mallService.deliverOrder(orderId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员获取所有商品
     */
    @GetMapping("/admin/products")
    public Result<List<PointsProduct>> getAllProducts() {
        try {
            List<PointsProduct> products = mallService.getAllProducts();
            return Result.success(products);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员新增/编辑商品
     */
    @PostMapping("/admin/product")
    public Result<PointsProduct> saveProduct(
            @RequestHeader("Authorization") String authorization,
            @RequestBody PointsProduct product) {
        try {
            // 验证管理员权限
            Long userId = getUserIdFromToken(authorization);
            if (!isAdmin(userId)) {
                return Result.error("无权限操作");
            }

            PointsProduct savedProduct = mallService.saveProduct(product);
            return Result.success(savedProduct);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员删除商品
     */
    @DeleteMapping("/admin/product/{id}")
    public Result<?> deleteProduct(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long id) {
        try {
            Long userId = getUserIdFromToken(authorization);
            if (!isAdmin(userId)) {
                return Result.error("无权限操作");
            }

            mallService.deleteProduct(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员上架/下架商品
     */
    @PutMapping("/admin/product/status")
    public Result<?> updateProductStatus(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Object> request) {
        try {
            Long userId = getUserIdFromToken(authorization);
            if (!isAdmin(userId)) {
                return Result.error("无权限操作");
            }

            Long productId = Long.valueOf(request.get("id").toString());
            Boolean enabled = (Boolean) request.get("enabled");

            PointsProduct product = mallService.getProductById(productId);
            product.setEnabled(enabled);
            product.setUpdateTime(java.time.LocalDateTime.now());
            mallService.saveProduct(product);

            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员上传商品图片
     */
    @PostMapping("/admin/upload/image")
    public Result<Map<String, String>> uploadImage(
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
            String imageUrl = fileService.uploadFile(file, "product");

            Map<String, String> result = new HashMap<>();
            result.put("url", imageUrl);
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
            var user = pointsService.getUserById(userId);
            return "ADMIN".equals(user.getRole());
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
