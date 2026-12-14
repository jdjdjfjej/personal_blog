package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.dto.ArticleReviewDTO;
import com.blog.entity.Article;
import com.blog.enums.ReviewStatus;
import com.blog.mapper.ArticleMapper;
import com.blog.service.ArticleReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章审核服务实现
 */
@Service
public class ArticleReviewServiceImpl implements ArticleReviewService {
    
    @Autowired
    private ArticleMapper articleMapper;
    
    /**
     * 审核文章
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Article reviewArticle(ArticleReviewDTO reviewDTO) {
        // 1. 查询文章
        Article article = articleMapper.selectById(reviewDTO.getArticleId());
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        
        // 2. 检查文章状态
        if (!ReviewStatus.PENDING.name().equals(article.getReviewStatus())) {
            throw new RuntimeException("该文章已审核，无需重复审核");
        }
        
        // 3. 验证审核状态
        String newStatus = reviewDTO.getReviewStatus();
        if (!ReviewStatus.APPROVED.name().equals(newStatus) 
                && !ReviewStatus.REJECTED.name().equals(newStatus)) {
            throw new RuntimeException("审核状态无效");
        }

        // 4. 更新文章状态
        article.setReviewStatus(newStatus);
        
        // 5. 如果审核通过，设置发布时间
        if (ReviewStatus.APPROVED.name().equals(newStatus)) {
            article.setPublishTime(LocalDateTime.now());
        } else {
            // 如果拒绝，清空发布时间
            article.setPublishTime(null);
        }
        
        // 6. 保存审核结果
        articleMapper.updateById(article);
        
        return article;
    }
    
    /**
     * 获取待审核文章列表
     */
    @Override
    public List<Article> getPendingArticles() {
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Article::getReviewStatus, ReviewStatus.PENDING.name())
                .orderByDesc(Article::getCreateTime);
        
        return articleMapper.selectList(queryWrapper);
    }
    
    /**
     * 批量审核文章
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchReview(List<Long> articleIds, String reviewStatus) {
        if (articleIds == null || articleIds.isEmpty()) {
            throw new RuntimeException("文章ID列表不能为空");
        }
        
        // 验证审核状态
        if (!ReviewStatus.APPROVED.name().equals(reviewStatus) 
                && !ReviewStatus.REJECTED.name().equals(reviewStatus)) {
            throw new RuntimeException("审核状态无效");
        }
        
        int successCount = 0;
        
        for (Long articleId : articleIds) {
            try {
                Article article = articleMapper.selectById(articleId);
                
                if (article != null && ReviewStatus.PENDING.name().equals(article.getReviewStatus())) {
                    article.setReviewStatus(reviewStatus);
                    
                    // 如果审核通过，设置发布时间
                    if (ReviewStatus.APPROVED.name().equals(reviewStatus)) {
                        article.setPublishTime(LocalDateTime.now());
                    }
                    
                    articleMapper.updateById(article);
                    successCount++;
                }
            } catch (Exception e) {
                System.err.println("批量审核失败，文章ID: " + articleId + ", 错误: " + e.getMessage());
            }
        }
        
        return successCount;
    }
}
