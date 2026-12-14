package com.blog.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 文章审核 DTO
 */
@Data
public class ArticleReviewDTO {
    
    /**
     * 文章ID
     */
    @NotNull(message = "文章ID不能为空")
    private Long articleId;
    
    /**
     * 审核状态：APPROVED-通过，REJECTED-拒绝
     */
    @NotBlank(message = "审核状态不能为空")
    private String reviewStatus;
    

}
