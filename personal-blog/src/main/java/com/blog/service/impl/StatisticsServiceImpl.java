package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.User;
import com.blog.enums.ReviewStatus;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.UserMapper;
import com.blog.service.StatisticsService;
import com.blog.utils.UserContext;
import com.blog.vo.ArticleStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private CommentMapper commentMapper;
    
    /**
     * 查询文章点击量统计（管理员查看所有）
     */
    @Override
    public Page<ArticleStatisticsVO> getArticleStatistics(Integer page, Integer size, Long categoryId, String sortField) {
        // 1. 构建分页对象
        Page<Article> articlePage = new Page<>(page, size);
        
        // 2. 构建查询条件
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询已审核通过的文章
        queryWrapper.eq(Article::getReviewStatus, ReviewStatus.APPROVED.name());
        
        // 分类筛选
        if (categoryId != null) {
            queryWrapper.eq(Article::getCategoryId, categoryId);
        }
        
        // 排序
        if ("comment_count".equals(sortField)) {
            // 按评论数排序（需要在查询后处理）
            queryWrapper.orderByDesc(Article::getCreateTime);
        } else {
            // 默认按点击量排序
            queryWrapper.orderByDesc(Article::getViewCount);
        }
        
        // 3. 查询
        Page<Article> result = articleMapper.selectPage(articlePage, queryWrapper);
        
        // 4. 转换为统计 VO
        Page<ArticleStatisticsVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<ArticleStatisticsVO> voList = result.getRecords().stream()
                .map(this::convertToStatisticsVO)
                .collect(Collectors.toList());
        
        // 5. 如果按评论数排序，重新排序
        if ("comment_count".equals(sortField)) {
            voList.sort((a, b) -> b.getCommentCount().compareTo(a.getCommentCount()));
        }
        
        voPage.setRecords(voList);
        
        return voPage;
    }
    
    /**
     * 查询我的文章统计（用户查看自己的）
     */
    @Override
    public Page<ArticleStatisticsVO> getMyArticleStatistics(Integer page, Integer size) {
        // 1. 获取当前用户ID
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 2. 构建分页对象
        Page<Article> articlePage = new Page<>(page, size);
        
        // 3. 构建查询条件
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询当前用户的文章
        queryWrapper.eq(Article::getAuthorId, currentUserId);
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(Article::getCreateTime);
        
        // 4. 查询
        Page<Article> result = articleMapper.selectPage(articlePage, queryWrapper);
        
        // 5. 转换为统计 VO
        Page<ArticleStatisticsVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<ArticleStatisticsVO> voList = result.getRecords().stream()
                .map(this::convertToStatisticsVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }
    
    /**
     * 转换为统计 VO
     */
    private ArticleStatisticsVO convertToStatisticsVO(Article article) {
        ArticleStatisticsVO vo = new ArticleStatisticsVO();
        
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setAuthorId(article.getAuthorId());
        vo.setCategoryId(article.getCategoryId());
        vo.setViewCount(article.getViewCount());
        vo.setReviewStatus(article.getReviewStatus());
        
        // 查询作者信息
        User author = userMapper.selectById(article.getAuthorId());
        if (author != null) {
            vo.setAuthorName(author.getNickname() != null ? author.getNickname() : author.getUsername());
        }
        
        // 查询分类信息
        Category category = categoryMapper.selectById(article.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        
        // 查询评论数
        Integer commentCount = commentMapper.countByUserId(article.getId());
        vo.setCommentCount(commentCount != null ? commentCount : 0);
        
        // 设置审核状态描述
        if (ReviewStatus.PENDING.name().equals(article.getReviewStatus())) {
            vo.setReviewStatusDesc("待审核");
        } else if (ReviewStatus.APPROVED.name().equals(article.getReviewStatus())) {
            vo.setReviewStatusDesc("审核通过");
        } else if (ReviewStatus.REJECTED.name().equals(article.getReviewStatus())) {
            vo.setReviewStatusDesc("审核拒绝");
        }
        
        return vo;
    }
}
