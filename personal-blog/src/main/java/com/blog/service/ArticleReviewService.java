package com.blog.service;

import com.blog.dto.ArticleReviewDTO;
import com.blog.entity.Article;

import java.util.List;

/**
 * 文章审核服务接口
 */
public interface ArticleReviewService {
    
    /**
     * 审核文章
     * 
     * @param reviewDTO 审核信息
     * @return 审核后的文章
     */
    Article reviewArticle(ArticleReviewDTO reviewDTO);
    
    /**
     * 获取待审核文章列表
     * 
     * @return 待审核文章列表
     */
    List<Article> getPendingArticles();
    
    /**
     * 批量审核文章
     * 
     * @param articleIds 文章ID列表
     * @param reviewStatus 审核状态
     * @return 审核成功的数量
     */
    int batchReview(List<Long> articleIds, String reviewStatus);
}
