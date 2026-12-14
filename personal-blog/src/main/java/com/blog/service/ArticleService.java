package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.common.Result;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.vo.ArticleVO;

/**
 * 文章服务接口
 */
public interface ArticleService extends IService<Article> {
    
    /**
     * 创建文章
     * 
     * @param articleDTO 文章信息
     * @return 创建的文章
     */
    Article createArticle(ArticleDTO articleDTO);
    
    /**
     * 更新文章
     * 
     * @param articleDTO 文章信息
     * @return 更新后的文章
     */
    Result<Article> updateArticle(ArticleDTO articleDTO);
    
    /**
     * 删除文章
     * 
     * @param id 文章ID
     */
    Result deleteArticle(Long id);
    
    /**
     * 查询文章列表（前台）
     * 仅返回已审核通过的文章
     * 
     * @param queryDTO 查询条件
     * @return 文章分页列表
     */
    Page<ArticleVO> getArticleList(ArticleQueryDTO queryDTO);
    
    /**
     * 查询文章详情
     * 自动增加点击量
     * 
     * @param id 文章ID
     * @return 文章详情
     */
    ArticleVO getArticleDetail(Long id);
    
    /**
     * 查询我的文章列表
     * 
     * @param queryDTO 查询条件
     * @return 我的文章列表
     */
    Page<ArticleVO> getMyArticles(ArticleQueryDTO queryDTO);
    
    /**
     * 查询所有文章（后台管理）
     * 
     * @param queryDTO 查询条件
     * @return 所有文章列表
     */
    Page<ArticleVO> getAllArticles(ArticleQueryDTO queryDTO);

    /**
     * 文章点击量统计
     * @param id 文章ID
     * @return 统计结果
     */
    Integer getViewCount(Long id);
}
