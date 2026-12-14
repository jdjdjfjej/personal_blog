package com.blog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 文章实体类
 */
@Data
@TableName("article")
public class Article {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String content;
    
    private String summary;
    
    private Long authorId;
    
    private Long categoryId;
    
    private Integer viewCount;
    
    private String reviewStatus; // PENDING, APPROVED, REJECTED
    
    /** 封面图片URL（阿里云OSS） */
    private String imgUrl;
    
    private LocalDateTime publishTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private User author;
    
    @TableField(exist = false)
    private Category category;
    
    @TableField(exist = false)
    private Integer commentCount;
}
