package com.campus.waste.repository;

import com.campus.waste.entity.KnowledgeContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 知识内容 Repository
 */
@Repository
public interface KnowledgeContentRepository extends JpaRepository<KnowledgeContent, Long> {
    
    Page<KnowledgeContent> findByPublishedTrueOrderByCreateTimeDesc(Pageable pageable);
    
    Page<KnowledgeContent> findByCategoryAndPublishedTrue(String category, Pageable pageable);
    
    Page<KnowledgeContent> findByTitleContainingAndPublishedTrue(String keyword, Pageable pageable);
    
    List<KnowledgeContent> findTop10ByPublishedTrueOrderByViewCountDesc();
}
