package com.blog.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论响应 VO
 */
@Data
public class CommentVO {
    
    /**
     * 评论ID
     */
    private Long id;
    
    /**
     * 文章ID
     */
    private Long articleId;
    
    /**
     * 评论者用户ID
     */
    private Long userId;
    
    /**
     * 评论者用户名
     */
    private String username;
    
    /**
     * 评论者昵称
     */
    private String nickname;
    
    /**
     * 评论者头像
     */
    private String avatar;
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 评论时间
     */
    private LocalDateTime createTime;
}
