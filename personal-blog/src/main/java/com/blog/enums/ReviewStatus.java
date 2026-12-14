package com.blog.enums;

/**
 * 文章审核状态枚举
 */
public enum ReviewStatus {
    /**
     * 待审核
     */
    PENDING("待审核"),
    
    /**
     * 审核通过
     */
    APPROVED("审核通过"),
    
    /**
     * 审核拒绝
     */
    REJECTED("审核拒绝");
    
    private final String description;
    
    ReviewStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
