package com.campus.waste.service;

import com.campus.waste.entity.KnowledgeContent;
import com.campus.waste.repository.KnowledgeContentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 知识内容服务
 */
@Service
public class KnowledgeService {
    
    private final KnowledgeContentRepository knowledgeContentRepository;
    
    public KnowledgeService(KnowledgeContentRepository knowledgeContentRepository) {
        this.knowledgeContentRepository = knowledgeContentRepository;
    }
    
    /**
     * 获取已发布的内容列表（分页）
     */
    @Transactional(readOnly = true)
    public Page<KnowledgeContent> getPublishedContents(int page, int size) {
        return knowledgeContentRepository.findByPublishedTrueOrderByCreateTimeDesc(
                PageRequest.of(page, size));
    }

    /**
     * 获取所有内容（管理员）
     */
    @Transactional(readOnly = true)
    public List<KnowledgeContent> getAllContents() {
        return knowledgeContentRepository.findAll();
    }
    
    /**
     * 按分类获取内容
     */
    @Transactional(readOnly = true)
    public Page<KnowledgeContent> getContentsByCategory(String category, int page, int size) {
        return knowledgeContentRepository.findByCategoryAndPublishedTrue(category,
                PageRequest.of(page, size));
    }
    
    /**
     * 搜索内容
     */
    @Transactional(readOnly = true)
    public Page<KnowledgeContent> searchContents(String keyword, int page, int size) {
        return knowledgeContentRepository.findByTitleContainingAndPublishedTrue(keyword,
                PageRequest.of(page, size));
    }
    
    /**
     * 获取内容详情
     */
    @Transactional(readOnly = true)
    public KnowledgeContent getContentById(Long id) {
        return knowledgeContentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("内容不存在"));
    }
    
    /**
     * 增加阅读量
     */
    @Transactional
    public void incrementViewCount(Long id) {
        KnowledgeContent content = getContentById(id);
        content.setViewCount(content.getViewCount() + 1);
        knowledgeContentRepository.save(content);
    }
    
    /**
     * 保存内容（管理员）
     */
    @Transactional
    public KnowledgeContent saveContent(KnowledgeContent content) {
        return knowledgeContentRepository.save(content);
    }
    
    /**
     * 删除内容
     */
    @Transactional
    public void deleteContent(Long id) {
        knowledgeContentRepository.deleteById(id);
    }
    
    /**
     * 获取热门内容
     */
    @Transactional(readOnly = true)
    public List<KnowledgeContent> getHotContents() {
        return knowledgeContentRepository.findTop10ByPublishedTrueOrderByViewCountDesc();
    }
}
