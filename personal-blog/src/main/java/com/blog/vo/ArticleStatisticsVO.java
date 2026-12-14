package com.blog.vo;

import lombok.Data;

/**
 * 文章统计 VO
 */
@Data
public class ArticleStatisticsVO {
    
    /**
     * 文章ID
     */
    private Long id;
    
    /**
     * 文章标题
     */
    private String title;
    
    /**
     * 作者ID
     */
    private Long authorId;
    
    /**
     * 作者名称
     */
    private String authorName;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 点击量
     */
    private Integer viewCount;
    
    /**
     * 评论数
     */
    private Integer commentCount;
    
    /**
     * 审核状态
     */
    private String reviewStatus;
    
    /**
     * 审核状态描述
     */
    private String reviewStatusDesc;
}
