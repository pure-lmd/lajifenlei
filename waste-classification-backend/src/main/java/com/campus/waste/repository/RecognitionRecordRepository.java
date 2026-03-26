package com.campus.waste.repository;

import com.campus.waste.entity.RecognitionRecord;
import com.campus.waste.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 识别记录 Repository
 */
@Repository
public interface RecognitionRecordRepository extends JpaRepository<RecognitionRecord, Long> {

    Page<RecognitionRecord> findByUser(User user, Pageable pageable);

    List<RecognitionRecord> findByUserIdOrderByRecognitionTimeDesc(Long userId);

    Page<RecognitionRecord> findByUserIdAndRecognitionTimeAfter(Long userId, LocalDateTime time, Pageable pageable);
    
    /**
     * 按垃圾类型筛选
     */
    Page<RecognitionRecord> findByUserIdAndWasteType(Long userId, String type, Pageable pageable);
    
    /**
     * 按垃圾类型和时间筛选
     */
    Page<RecognitionRecord> findByUserIdAndWasteTypeAndRecognitionTimeAfter(Long userId, String type, LocalDateTime time, Pageable pageable);
}
