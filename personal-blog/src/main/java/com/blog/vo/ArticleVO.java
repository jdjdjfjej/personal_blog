package com.blog.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 文章响应 VO
 */
@Data
public class ArticleVO {
    
    /**
     * 文章ID
     */
    private Long id;
    
    /**
     * 文章标题
     */
    private String title;
    
    /**
     * 文章内容
     */
    private String content;
    
    /**
     * 文章摘要
     */
    private String summary;
    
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
     * 审核状态
     */
    private String reviewStatus;
    
    /**
     * 审核状态描述
     */
    private String reviewStatusDesc;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 评论数量
     */
    private Integer commentCount;
    
    /**
     * 封面图片URL
     */
    private String imgUrl;
}
