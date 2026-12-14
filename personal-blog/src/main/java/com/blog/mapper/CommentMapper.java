package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.Comment;
import com.blog.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论 Mapper 接口
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    /**
     * 根据文章ID查询评论列表（关联用户信息）
     */
    List<CommentVO> selectCommentVOsByArticleId(@Param("articleId") Long articleId);
    
    /**
     * 根据用户ID查询评论数量
     */
    Integer countByUserId(@Param("userId") Long userId);

    /**
     * 根据文章ID删除对应的评论
     */
    void deleteByArticleId(@Param("articleId") Long articleId);
}
