package com.campus.waste.service;

import com.campus.waste.entity.ExchangeOrder;
import com.campus.waste.entity.PointsProduct;
import com.campus.waste.repository.ExchangeOrderRepository;
import com.campus.waste.repository.PointsProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 积分商城服务
 */
@Service
public class MallService {
    
    private final PointsProductRepository pointsProductRepository;
    private final ExchangeOrderRepository exchangeOrderRepository;
    private final PointsService pointsService;
    
    public MallService(PointsProductRepository pointsProductRepository,
                      ExchangeOrderRepository exchangeOrderRepository,
                      PointsService pointsService) {
        this.pointsProductRepository = pointsProductRepository;
        this.exchangeOrderRepository = exchangeOrderRepository;
        this.pointsService = pointsService;
    }
    
    /**
     * 获取所有可用商品
     */
    @Transactional(readOnly = true)
    public List<PointsProduct> getAvailableProducts() {
        return pointsProductRepository.findByEnabledTrueOrderByRequiredPointsAsc();
    }

    /**
     * 管理员获取所有商品
     */
    @Transactional(readOnly = true)
    public List<PointsProduct> getAllProducts() {
        return pointsProductRepository.findAllByOrderByCreateTimeDesc();
    }
    
    /**
     * 获取商品详情
     */
    @Transactional(readOnly = true)
    public PointsProduct getProductById(Long productId) {
        return pointsProductRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("商品不存在"));
    }
    
    /**
     * 兑换商品
     */
    @Transactional
    public ExchangeOrder exchangeProduct(Long userId, Long productId) {
        PointsProduct product = getProductById(productId);
        
        if (!product.getEnabled()) {
            throw new RuntimeException("商品已下架");
        }
        
        if (product.getStock() <= 0) {
            throw new RuntimeException("商品库存不足");
        }
        
        // 扣减积分
        pointsService.deductPoints(userId, product.getRequiredPoints(), 
                "EXCHANGE", "兑换商品：" + product.getName());
        
        // 创建订单
        ExchangeOrder order = new ExchangeOrder();
        order.setOrderNo(generateOrderNo());
        order.setUser(pointsService.getUserById(userId));
        order.setProduct(product);
        order.setPoints(product.getRequiredPoints());
        order.setStatus("PENDING");
        
        // 扣减库存
        product.setStock(product.getStock() - 1);
        if (product.getStock() == 0) {
            product.setEnabled(false);
        }
        product.setUpdateTime(LocalDateTime.now());
        pointsProductRepository.save(product);
        
        return exchangeOrderRepository.save(order);
    }
    
    /**
     * 获取用户订单列表
     */
    @Transactional(readOnly = true)
    public List<ExchangeOrder> getUserOrders(Long userId) {
        return exchangeOrderRepository.findByUserOrderByCreateTimeDesc(
                pointsService.getUserById(userId));
    }
    
    /**
     * 管理员查看所有订单
     */
    @Transactional(readOnly = true)
    public List<ExchangeOrder> getAllOrders() {
        return exchangeOrderRepository.findAll();
    }
    
    /**
     * 审核订单
     */
    @Transactional
    public void auditOrder(Long orderId, Boolean approved, String remark) {
        ExchangeOrder order = exchangeOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        if ("APPROVED".equals(order.getStatus()) || "DELIVERED".equals(order.getStatus())) {
            throw new RuntimeException("订单已审核通过");
        }
        
        if ("CANCELLED".equals(order.getStatus())) {
            throw new RuntimeException("订单已取消");
        }
        
        if (approved) {
            order.setStatus("APPROVED");
            order.setRemark("审核通过：" + remark);
        } else {
            // 拒绝订单，退回积分
            order.setStatus("CANCELLED");
            order.setRemark("审核拒绝：" + remark);
            pointsService.addPoints(order.getUser().getId(), order.getPoints(), 
                    "REFUND", "订单被拒绝，积分退回：" + order.getOrderNo());
        }
        
        order.setAuditTime(LocalDateTime.now());
        exchangeOrderRepository.save(order);
    }
    
    /**
     * 标记订单为已发放
     */
    @Transactional
    public void deliverOrder(Long orderId) {
        ExchangeOrder order = exchangeOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        if (!"APPROVED".equals(order.getStatus())) {
            throw new RuntimeException("订单未审核通过");
        }
        
        order.setStatus("DELIVERED");
        exchangeOrderRepository.save(order);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "EX" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
    }
    
    /**
     * 保存商品（管理员）
     */
    @Transactional
    public PointsProduct saveProduct(PointsProduct product) {
        return pointsProductRepository.save(product);
    }
    
    /**
     * 删除商品
     */
    @Transactional
    public void deleteProduct(Long productId) {
        pointsProductRepository.deleteById(productId);
    }
}
