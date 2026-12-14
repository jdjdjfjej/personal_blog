package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.vo.ArticleStatisticsVO;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 查询文章点击量统计（管理员查看所有）
     * 
     * @param page 页码
     * @param size 每页大小
     * @param categoryId 分类ID（可选）
     * @param sortField 排序字段（view_count 或 comment_count）
     * @return 文章统计列表
     */
    Page<ArticleStatisticsVO> getArticleStatistics(Integer page, Integer size, Long categoryId, String sortField);
    
    /**
     * 查询我的文章统计（用户查看自己的）
     * 
     * @param page 页码
     * @param size 每页大小
     * @return 我的文章统计列表
     */
    Page<ArticleStatisticsVO> getMyArticleStatistics(Integer page, Integer size);
}
