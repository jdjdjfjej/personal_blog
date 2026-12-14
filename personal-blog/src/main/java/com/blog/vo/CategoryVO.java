package com.blog.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 分类响应 VO（包含文章列表）
 */
@Data
public class CategoryVO {
    
    /**
     * 分类ID
     */
    private Long id;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 分类描述
     */
    private String description;
    
    /**
     * 排序顺序
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 该分类下的文章数量
     */
    private Integer articleCount;
    
    /**
     * 该分类下的已审核文章列表
     */
    private List<ArticleVO> articles;
}
