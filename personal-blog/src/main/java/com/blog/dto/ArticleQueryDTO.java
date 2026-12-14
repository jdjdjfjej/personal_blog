package com.blog.dto;

import lombok.Data;

/**
 * 文章查询 DTO
 */
@Data
public class ArticleQueryDTO {
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 审核状态
     */
    private String reviewStatus;
    
    /**
     * 作者ID
     */
    private Long authorId;
    
    /**
     * 关键词（搜索标题和内容）
     */
    private String keyword;
    
    /**
     * 当前页码
     */
    private Integer page = 1;
    
    /**
     * 每页数量
     */
    private Integer size = 10;
    
    /**
     * 排序字段
     */
    private String sortField = "create_time";
    
    /**
     * 排序方式：asc/desc
     */
    private String sortOrder = "desc";
}
