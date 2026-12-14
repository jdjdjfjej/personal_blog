package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.Category;
import com.blog.vo.ArticleVO;
import com.blog.vo.CategoryVO;

import java.util.List;

public interface CategoryService extends IService<Category> {
    
    /**
     * 根据ID删除分类
     * 
     * @param id 分类ID
     */
    void deleteById(Long id);
    
    /**
     * 查询所有分类及其已审核文章数量
     * 
     * @return 分类列表（包含文章数量）
     */
    List<Category> getCategoriesWithArticleCount();
    
    /**
     * 查询指定分类下的已审核文章列表
     * 
     * @param categoryId 分类ID
     * @return 已审核的文章列表
     */
    List<ArticleVO> getApprovedArticlesByCategoryId(Long categoryId);
    
    /**
     * 查询所有分类及其已审核文章列表
     * 
     * @return 分类列表（包含文章列表）
     */
    List<CategoryVO> getCategoriesWithArticles();
}
