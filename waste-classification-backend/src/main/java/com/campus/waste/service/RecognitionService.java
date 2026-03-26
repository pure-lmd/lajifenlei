package com.campus.waste.service;

import com.campus.waste.entity.RecognitionRecord;
import com.campus.waste.entity.User;
import com.campus.waste.repository.RecognitionRecordRepository;
import com.campus.waste.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 垃圾识别服务
 */
@Service
public class RecognitionService {
    
    private final RecognitionRecordRepository recognitionRecordRepository;
    private final UserRepository userRepository;
    private final BaiduAiService baiduAiService;
    private final FileService fileService;
    private final PointsService pointsService;
    
    public RecognitionService(RecognitionRecordRepository recognitionRecordRepository,
                             UserRepository userRepository,
                             BaiduAiService baiduAiService,
                             FileService fileService,
                             PointsService pointsService) {
        this.recognitionRecordRepository = recognitionRecordRepository;
        this.userRepository = userRepository;
        this.baiduAiService = baiduAiService;
        this.fileService = fileService;
        this.pointsService = pointsService;
    }
    
    /**
     * 识别垃圾图片
     */
    @Transactional
    public RecognitionRecord recognize(Long userId, MultipartFile file) throws Exception {
        // 上传图片到本地
        String imageUrl = fileService.uploadFile(file, "recognition");

        // 调用百度 AI 识别
        byte[] imageBytes = file.getBytes();
        BaiduAiService.RecognitionResult aiResult = baiduAiService.recognizeWaste(imageBytes);

        // 保存识别记录
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        RecognitionRecord record = new RecognitionRecord();
        record.setUser(user);
        record.setImageUrl(imageUrl);
        record.setWasteType(aiResult.getWasteType());
        record.setSuggestion(aiResult.getSuggestion());
        record.setNote(aiResult.getNote());
        record.setSuccess(aiResult.getSuccess());

        recognitionRecordRepository.save(record);

        // 识别成功则奖励积分
        if (aiResult.getSuccess()) {
            pointsService.addPoints(userId, aiResult.getPointsEarned(), "RECOGNITION", "AI 识别垃圾");
        }

        return record;
    }
    
    /**
     * 获取用户的识别记录（分页，支持筛选）
     */
    @Transactional(readOnly = true)
    public Page<RecognitionRecord> getUserRecords(Long userId, int page, int size, String type, Integer timeRange) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        LocalDateTime startTime = null;
        if (timeRange != null) {
            startTime = LocalDateTime.now().minusDays(timeRange);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recognitionTime"));
        
        // 根据条件筛选
        if (type != null && !type.isEmpty() && startTime != null) {
            // 同时按类型和时间筛选
            return recognitionRecordRepository.findByUserIdAndWasteTypeAndRecognitionTimeAfter(userId, type, startTime, pageable);
        } else if (type != null && !type.isEmpty()) {
            // 只按类型筛选
            return recognitionRecordRepository.findByUserIdAndWasteType(userId, type, pageable);
        } else if (startTime != null) {
            // 只按时间筛选
            return recognitionRecordRepository.findByUserIdAndRecognitionTimeAfter(userId, startTime, pageable);
        } else {
            // 无筛选条件
            return recognitionRecordRepository.findByUser(user, pageable);
        }
    }
    
    /**
     * 获取用户的识别记录（全部）
     */
    @Transactional(readOnly = true)
    public List<RecognitionRecord> getUserRecordsAll(Long userId) {
        return recognitionRecordRepository.findByUserIdOrderByRecognitionTimeDesc(userId);
    }
    
    /**
     * 获取最近 7 天的识别记录
     */
    @Transactional(readOnly = true)
    public Page<RecognitionRecord> getRecentRecords(Long userId, int page, int size) {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recognitionTime"));
        return recognitionRecordRepository.findByUserIdAndRecognitionTimeAfter(userId, sevenDaysAgo, pageable);
    }
    
    /**
     * 管理员查看所有记录
     */
    @Transactional(readOnly = true)
    public Page<RecognitionRecord> getAllRecords(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recognitionTime"));
        return recognitionRecordRepository.findAll(pageable);
    }

    /**
     * 删除识别记录
     */
    @Transactional
    public void deleteRecord(Long id, Long userId) {
        RecognitionRecord record = recognitionRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        // 验证是否属于当前用户
        if (!record.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权删除该记录");
        }
        
        // 删除文件
        try {
            fileService.deleteFile(record.getImageUrl());
        } catch (Exception e) {
            // 忽略文件删除错误
        }
        
        recognitionRecordRepository.delete(record);
    }
}
