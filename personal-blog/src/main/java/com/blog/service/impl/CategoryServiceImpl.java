package com.blog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.entity.Category;
import com.blog.mapper.CategoryMapper;
import com.blog.service.CategoryService;
import com.blog.vo.ArticleVO;
import com.blog.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;
    
    /**
     * 新增分类
     * 
     * @param category 分类
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Category category) {
        return super.save(category);
    }
    
    /**
     * 修改分类
     * 
     * @param category 分类
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Category category) {
        return super.updateById(category);
    }
    
    /**
     * 根据ID删除分类
     * @param id 分类ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        // 1. 先检查该分类下是否有文章
        Integer articleCount = categoryMapper.countArticlesByCategoryId(id);
        if (articleCount != null && articleCount > 0) {
            throw new RuntimeException("该分类下存在文章，无法删除");
        }
        
        // 2. 删除数据库记录
        categoryMapper.deleteById(id);
    }
    
    /**
     * 查询分类列表
     * @return 分类列表
     */
    @Override
    public List<Category> list() {
        return super.list();
    }
    
    /**
     * 查询所有分类及其已审核文章数量
     * 
     * @return 分类列表（包含文章数量）
     */
    @Override
    public List<Category> getCategoriesWithArticleCount() {
        return categoryMapper.selectCategoriesWithArticleCount();
    }
    
    /**
     * 查询指定分类下的已审核文章列表
     * 
     * @param categoryId 分类ID
     * @return 已审核的文章列表
     */
    @Override
    public List<ArticleVO> getApprovedArticlesByCategoryId(Long categoryId) {
        return categoryMapper.selectApprovedArticlesByCategoryId(categoryId);
    }
    
    /**
     * 查询所有分类及其已审核文章列表
     * @return 分类列表（包含文章列表）
     */
    @Override
    public List<CategoryVO> getCategoriesWithArticles() {
        // 1. 查询所有分类及文章数量
        List<Category> categories = getCategoriesWithArticleCount();
        
        // 2. 转换为 CategoryVO 并查询每个分类下的文章
        List<CategoryVO> categoryVOList = new ArrayList<>();
        for (Category category : categories) {
            CategoryVO categoryVO = new CategoryVO();
            BeanUtils.copyProperties(category, categoryVO);
            
            // 查询该分类下的已审核文章
            List<ArticleVO> articles = categoryMapper.selectApprovedArticlesByCategoryId(category.getId());
            categoryVO.setArticles(articles);
            categoryVO.setArticleCount(articles.size());
            
            categoryVOList.add(categoryVO);
        }
        
        return categoryVOList;
    }
}
