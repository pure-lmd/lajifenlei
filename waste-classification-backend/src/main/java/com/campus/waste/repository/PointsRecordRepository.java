package com.campus.waste.repository;

import com.campus.waste.entity.PointsRecord;
import com.campus.waste.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 积分记录 Repository
 */
@Repository
public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {

    Page<PointsRecord> findByUser(User user, Pageable pageable);

    Page<PointsRecord> findByUserAndType(User user, String type, Pageable pageable);

    List<PointsRecord> findByUserIdOrderByCreateTimeDesc(Long userId);
}
