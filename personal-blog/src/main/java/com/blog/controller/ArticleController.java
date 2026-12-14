package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.common.Result;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.service.ArticleService;
import com.blog.vo.ArticleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章控制器
 */
@RestController
@RequestMapping("/articles")
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;

    /**
     * 创建文章
     * 权限：需要 article:create 权限
     * @param articleDTO 文章信息
     * @return 创建的文章
     */
    @PostMapping
    @PreAuthorize("hasAuthority('article:create')")
    public Result<Article> createArticle(@Validated @RequestBody ArticleDTO articleDTO) {
        try {
            Article article = articleService.createArticle(articleDTO);
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询文章列表（前台）
     * 无需登录，仅返回已审核通过的文章
     * 支持分页、分类筛选、关键词搜索
     * @param queryDTO 查询条件
     * @return 文章分页列表
     */
    @GetMapping
    public Result<Page<ArticleVO>> getArticleList(ArticleQueryDTO queryDTO) {
        try {
            Page<ArticleVO> page = articleService.getArticleList(queryDTO);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询文章详情
     * 无需登录
     * 自动增加点击量
     * @param id 文章ID
     * @return 文章详情
     */
    @GetMapping("/{id:\\d+}")
    public Result<ArticleVO> getArticleDetail(@PathVariable Long id) {
        try {
            ArticleVO article = articleService.getArticleDetail(id);
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新文章
     * 权限：需要 article:update 权限
     * 业务规则：只能更新自己的文章
     * @param id 文章ID
     * @param articleDTO 文章信息
     * @return 更新后的文章
     */
    @PutMapping("/{id:\\d+}")
    @PreAuthorize("hasAuthority('article:update')")
    public Result<Article> updateArticle(@PathVariable Long id, 
                                         @Validated @RequestBody ArticleDTO articleDTO) {
        try {
            articleDTO.setId(id);
            Result<Article> articleResult = articleService.updateArticle(articleDTO);
            return Result.success(articleResult.getData());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除文章
     * 权限：需要 article:delete 权限
     * 业务规则：只能删除自己的文章
     * @param id 文章ID
     * @return 删除结果
     */
    @DeleteMapping("/{id:\\d+}")
    @PreAuthorize("hasAuthority('article:delete')")
    public Result deleteArticle(@PathVariable Long id) {
        return articleService.deleteArticle(id);
    }

    /**
     * 查询我的文章列表
     * 权限：需要登录
     * 返回当前用户的所有文章（包括待审核、已审核、已拒绝）
     * @param queryDTO 查询条件
     * @return 我的文章列表
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public Result<Page<ArticleVO>> getMyArticles(ArticleQueryDTO queryDTO) {
        try {
            Page<ArticleVO> page = articleService.getMyArticles(queryDTO);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询所有文章（后台管理）
     * 权限：需要 article:read:all 权限（管理员）
     * 返回所有文章，包括所有状态
     * @param queryDTO 查询条件
     * @return 所有文章列表
     */
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('article:read:all')")
    public Result<Page<ArticleVO>> getAllArticles(ArticleQueryDTO queryDTO) {
        try {
            Page<ArticleVO> page = articleService.getAllArticles(queryDTO);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    /**
     * 文章点击量统计
     * @param id 文章ID
     */
    @GetMapping("/liked/{id}")
    @PreAuthorize("hasAuthority('article:read')")
    public Result<Integer> getViewCount(@PathVariable Long id){
        Integer i = articleService.getViewCount(id);
        return Result.success(i);

    }
}
