package com.blog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.Result;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Comment;
import com.blog.enums.ReviewStatus;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.CommentMapper;
import com.blog.service.StatisticsService;
import com.blog.vo.ArticleStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private CommentMapper commentMapper;
    
    /**
     * 获取控制台统计数据
     * 
     * 权限：需要管理员权限
     * 
     * @return 统计数据（文章总数、分类总数、评论总数、待审核数）
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('statistics:read')")
    public Result<Map<String, Long>> getDashboardStats() {
        Map<String, Long> stats = new HashMap<>();
        
        // 文章总数
        Long articleCount = articleMapper.selectCount(null);
        stats.put("articleCount", articleCount);
        
        // 分类总数
        Long categoryCount = categoryMapper.selectCount(null);
        stats.put("categoryCount", categoryCount);
        
        // 评论总数
        Long commentCount = commentMapper.selectCount(null);
        stats.put("commentCount", commentCount);
        
        // 待审核文章数
        LambdaQueryWrapper<Article> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Article::getReviewStatus, ReviewStatus.PENDING.name());
        Long pendingCount = articleMapper.selectCount(pendingWrapper);
        stats.put("pendingCount", pendingCount);
        
        return Result.success(stats);
    }
    
    /**
     * 查询文章点击量统计（管理员查看所有）
     * 
     * 权限：需要 statistics:read 权限（管理员）
     * 
     * @param page 页码
     * @param size 每页大小
     * @param categoryId 分类ID（可选）
     * @param sortField 排序字段（view_count 或 comment_count）
     * @return 文章统计列表
     */
    @GetMapping("/articles")
    @PreAuthorize("hasAuthority('statistics:read')")
    public Result<Page<ArticleStatisticsVO>> getArticleStatistics(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "view_count") String sortField) {
        try {
            Page<ArticleStatisticsVO> result = statisticsService.getArticleStatistics(page, size, categoryId, sortField);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询我的文章统计（用户查看自己的）
     * 
     * 权限：需要 statistics:read:own 权限（普通用户）
     * 
     * @param page 页码
     * @param size 每页大小
     * @return 我的文章统计列表
     */
    @GetMapping("/my-articles")
    @PreAuthorize("hasAuthority('statistics:read:own')")
    public Result<Page<ArticleStatisticsVO>> getMyArticleStatistics(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<ArticleStatisticsVO> result = statisticsService.getMyArticleStatistics(page, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
