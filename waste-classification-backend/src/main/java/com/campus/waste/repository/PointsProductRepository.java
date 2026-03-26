package com.campus.waste.repository;

import com.campus.waste.entity.PointsProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 积分商品 Repository
 */
@Repository
public interface PointsProductRepository extends JpaRepository<PointsProduct, Long> {

    List<PointsProduct> findByEnabledTrueOrderByRequiredPointsAsc();
    
    List<PointsProduct> findAllByOrderByCreateTimeDesc();
}
