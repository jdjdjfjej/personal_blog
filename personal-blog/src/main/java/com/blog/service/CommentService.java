package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.dto.CommentDTO;
import com.blog.entity.Comment;
import com.blog.vo.CommentVO;

import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService extends IService<Comment> {
    
    /**
     * 创建评论
     * 
     * @param commentDTO 评论信息
     * @return 创建的评论
     */
    Comment createComment(CommentDTO commentDTO);
    
    /**
     * 根据文章ID查询评论列表
     * 
     * @param articleId 文章ID
     * @return 评论列表（包含用户信息）
     */
    List<CommentVO> getCommentsByArticleId(Long articleId);
    
    /**
     * 删除评论
     * 
     * @param id 评论ID
     */
    void deleteComment(Long id);
    
    /**
     * 查询用户的评论数量
     * 
     * @param userId 用户ID
     * @return 评论数量
     */
    Integer getCommentCountByUserId(Long userId);
}
