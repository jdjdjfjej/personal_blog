package com.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.vo.ArticleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类 Mapper 接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 根据分类ID查询文章
     */
    Article selectArticleByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 查询分类下的文章数量
     */
    Integer countArticlesByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * 查询指定分类下的已审核文章列表
     */
    List<ArticleVO> selectApprovedArticlesByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * 查询所有分类及其已审核文章数量
     */
    List<Category> selectCategoriesWithArticleCount();
}
