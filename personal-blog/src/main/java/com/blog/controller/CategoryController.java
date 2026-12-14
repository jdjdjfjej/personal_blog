package com.blog.controller;

import com.blog.common.Result;
import com.blog.entity.Category;
import com.blog.service.CategoryService;
import com.blog.vo.ArticleVO;
import com.blog.vo.CategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 新增分类
     * @param category 分类
     * @return 创建结果
     */
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('category:create')")
    public Result<Void> create(@Valid @RequestBody Category category) {
        categoryService.save(category);
        return Result.success();
    }

    /**
     * 修改分类
     * @param category 分类
     * @return 更新结果
     */
    @PutMapping("/update")
    @PreAuthorize("hasAuthority('category:update')")
    public Result<Void> update(@Valid @RequestBody Category category) {
        categoryService.updateById(category);
        return Result.success();
    }

    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('category:delete')")
    public Result<Void> delete(@PathVariable Long id) {

        try {
            categoryService.deleteById(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }

    }
    
    /**
     * 查询分类列表（基础信息）
     * @return 分类列表
     */
    @GetMapping("/list")
    public Result<List<Category>> list() {
        List<Category> list = categoryService.list();
        return Result.success(list);
    }
    
    /**
     * 查询所有分类及其已审核文章数量
     * @return 分类列表（包含文章数量）
     */
    @GetMapping("/list-with-count")
    public Result<List<Category>> listWithCount() {
        List<Category> list = categoryService.getCategoriesWithArticleCount();
        return Result.success(list);
    }
    
    /**
     * 查询指定分类下的已审核文章列表
     * @param categoryId 分类ID
     * @return 已审核的文章列表
     */
    @GetMapping("/{categoryId}/articles")
    public Result<List<ArticleVO>> getArticlesByCategoryId(@PathVariable Long categoryId) {
        List<ArticleVO> articles = categoryService.getApprovedArticlesByCategoryId(categoryId);
        return Result.success(articles);
    }
    
    /**
     * 查询所有分类及其已审核文章列表
     * @return 分类列表（包含文章列表）
     */
    @GetMapping("/list-with-articles")
    public Result<List<CategoryVO>> listWithArticles() {
        List<CategoryVO> list = categoryService.getCategoriesWithArticles();
        return Result.success(list);
    }
}
