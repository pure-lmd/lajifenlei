package com.campus.waste.repository;

import com.campus.waste.entity.ExchangeOrder;
import com.campus.waste.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 兑换订单 Repository
 */
@Repository
public interface ExchangeOrderRepository extends JpaRepository<ExchangeOrder, Long> {
    
    Optional<ExchangeOrder> findByOrderNo(String orderNo);
    
    List<ExchangeOrder> findByUserOrderByCreateTimeDesc(User user);
    
    List<ExchangeOrder> findByStatusOrderByCreateTimeDesc(String status);
}
