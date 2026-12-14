package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.ArticleReviewDTO;
import com.blog.entity.Article;
import com.blog.service.ArticleReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文章审核控制器
 * 
 * 功能：
 * 1. 查看待审核文章列表
 * 2. 审核文章（通过/拒绝）
 * 3. 批量审核文章
 * 
 * 权限：仅管理员可访问
 */
@RestController
@RequestMapping("/articles/review")
public class ArticleReviewController {
    
    @Autowired
    private ArticleReviewService articleReviewService;
    
    /**
     * 获取待审核文章列表
     * 
     * 权限：需要 article:review 权限（管理员）
     */
    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('article:review')")
    public Result<List<Article>> getPendingArticles() {
        List<Article> articles = articleReviewService.getPendingArticles();
        return Result.success(articles);
    }
    
    /**
     * 审核文章
     * 权限：需要 article:review 权限（管理员）
     * @param reviewDTO 审核信息
     * @return 审核结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('article:review')")
    public Result<Article> reviewArticle(@Validated @RequestBody ArticleReviewDTO reviewDTO) {
        try {
            Article article = articleReviewService.reviewArticle(reviewDTO);
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 批量审核文章
     * 
     * 权限：需要 article:review 权限（管理员）
     * 
     * @param params 包含 articleIds 和 reviewStatus
     * @return 审核成功的数量
     */
    @PostMapping("/batch")
    @PreAuthorize("hasAuthority('article:review')")
    public Result<Integer> batchReview(@RequestBody Map<String, Object> params) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> articleIds = (List<Long>) params.get("articleIds");
            String reviewStatus = (String) params.get("reviewStatus");
            
            int successCount = articleReviewService.batchReview(articleIds, reviewStatus);
            return Result.success(successCount);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 审核通过文章（快捷方式）
     * 
     * @param id 文章ID
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('article:review')")
    public Result<Article> approveArticle(@PathVariable Long id) {
        ArticleReviewDTO reviewDTO = new ArticleReviewDTO();
        reviewDTO.setArticleId(id);
        reviewDTO.setReviewStatus("APPROVED");
        
        try {
            Article article = articleReviewService.reviewArticle(reviewDTO);
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 拒绝文章（快捷方式）
     * 
     * @param id 文章ID
     * @param params 包含 reviewRemark（审核意见）
     */
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('article:review')")
    public Result<Article> rejectArticle(@PathVariable Long id, @RequestBody Map<String, String> params) {
        ArticleReviewDTO reviewDTO = new ArticleReviewDTO();
        reviewDTO.setArticleId(id);
        reviewDTO.setReviewStatus("REJECTED");

        
        try {
            Article article = articleReviewService.reviewArticle(reviewDTO);
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
