package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.CommentDTO;
import com.blog.entity.Comment;
import com.blog.service.CommentService;
import com.blog.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 发表评论
     * 
     * @param commentDTO 评论信息
     * @return 创建的评论
     */
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('comment:create')")
    public Result<Comment> createComment(@Validated @RequestBody CommentDTO commentDTO) {
        Comment comment = commentService.createComment(commentDTO);
        return Result.success(comment);
    }
    
    /**
     * 根据文章ID查询评论列表
     * @param articleId 文章ID
     * @return 评论列表
     */
    @GetMapping("/article/{articleId}")
    public Result<List<CommentVO>> getCommentsByArticleId(@PathVariable Long articleId) {
        List<CommentVO> comments = commentService.getCommentsByArticleId(articleId);
        return Result.success(comments);
    }
    
    /**
     * 删除评论
     * @param id 评论ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('comment:delete')")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }
    
    /**
     * 查询用户的评论数量
     * 
     * @param userId 用户ID
     * @return 评论数量
     */
    @GetMapping("/count/{userId}")
    public Result<Integer> getCommentCountByUserId(@PathVariable Long userId) {
        Integer count = commentService.getCommentCountByUserId(userId);
        return Result.success(count);
    }
}
