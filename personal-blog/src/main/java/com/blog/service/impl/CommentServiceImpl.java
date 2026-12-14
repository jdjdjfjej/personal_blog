package com.blog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.dto.CommentDTO;
import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CommentMapper;
import com.blog.service.CommentService;
import com.blog.utils.UserContext;
import com.blog.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 评论服务实现类
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private HttpServletRequest request;

    /**
     * 创建评论
     *
     * @param commentDTO 评论信息
     * @return 创建的评论
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment createComment(CommentDTO commentDTO) {
        // 1. 验证文章是否存在
        Article article = articleMapper.selectById(commentDTO.getArticleId());
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }

        // 2. 获取当前登录用户ID
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }

        // 3. 创建评论对象
        Comment comment = new Comment();
        comment.setArticleId(commentDTO.getArticleId());
        comment.setUserId(userId);
        comment.setContent(commentDTO.getContent());

        // 4. 获取用户IP地址
        String ipAddress = getClientIpAddress();
        comment.setIpAddress(ipAddress);

        // 5. 保存评论
        commentMapper.insert(comment);

        return comment;
    }

    /**
     * 根据文章ID查询评论列表
     * @param articleId 文章ID
     * @return 评论列表（包含用户信息）
     */
    @Override
    public List<CommentVO> getCommentsByArticleId(Long articleId) {
        return commentMapper.selectCommentVOsByArticleId(articleId);
    }

    /**
     * 删除评论
     * @param id 评论ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        // 1. 查询评论是否存在
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        // 2. 获取当前登录用户
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 3. 权限检查：只有评论作者或管理员才能删除
        User currentUser = UserContext.getCurrentUser();
        boolean isOwner = comment.getUserId().equals(userId);
        boolean isAdmin = currentUser.getRoles() != null && 
                          currentUser.getRoles().stream()
                              .anyMatch(role -> "ADMIN".equals(role.getRoleCode()));
        
        if (!isOwner && !isAdmin) {
            throw new RuntimeException("您没有权限删除此评论");
        }
        
        // 4. 删除评论
        commentMapper.deleteById(id);
    }
    
    /**
     * 查询用户的评论数量
     * @param userId 用户ID
     * @return 评论数量
     */
    @Override
    public Integer getCommentCountByUserId(Long userId) {
        return commentMapper.countByUserId(userId);
    }
    
    /**
     * 获取客户端真实IP地址
     * @return IP地址
     */
    private String getClientIpAddress() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 处理多个IP的情况（取第一个）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }
}
