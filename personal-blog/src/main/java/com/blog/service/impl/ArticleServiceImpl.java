package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.common.Result;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.User;
import com.blog.enums.ReviewStatus;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.UserMapper;
import com.blog.service.ArticleService;
import com.blog.utils.UserContext;
import com.blog.vo.ArticleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * 文章服务实现类
 */
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 创建文章
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Article createArticle(ArticleDTO articleDTO) {
        // 1. 获取当前用户
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("请先登录");
        }
        
        // 2. 验证分类是否存在
        Category category = categoryMapper.selectById(articleDTO.getCategoryId());
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        
        // 3. 创建文章对象
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        
        // 4. 设置默认值
        article.setAuthorId(currentUserId);
        article.setReviewStatus(ReviewStatus.PENDING.name());  // 待审核
        article.setViewCount(0);  // 初始点击量为0
        
        // 5. 保存文章
        this.save(article);
        
        System.out.println("文章创建成功: ID=" + article.getId() + ", 作者ID=" + currentUserId);
        
        return article;
    }

    /**
     * 更新文章
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Article> updateArticle(ArticleDTO articleDTO) {
        // 1. 验证文章ID
        if (articleDTO.getId() == null) {
            throw new RuntimeException("文章ID不能为空");
        }
        
        // 2. 查询原文章
        Article existingArticle = this.getById(articleDTO.getId());
        if (existingArticle == null) {
            throw new RuntimeException("文章不存在");
        }
        
        // 3. 权限检查：只能编辑自己的文章
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("请先登录");
        }
        
        if (!existingArticle.getAuthorId().equals(currentUserId)) {
            throw new RuntimeException("您只能编辑自己的文章");
        }
        
        // 4. 验证分类是否存在
        if (articleDTO.getCategoryId() != null) {
            Category category = categoryMapper.selectById(articleDTO.getCategoryId());
            if (category == null) {
                throw new RuntimeException("分类不存在");
            }
        }
        
        // 5. 更新文章信息
        existingArticle.setTitle(articleDTO.getTitle());
        existingArticle.setContent(articleDTO.getContent());
        existingArticle.setSummary(articleDTO.getSummary());
        existingArticle.setCategoryId(articleDTO.getCategoryId());
        existingArticle.setImgUrl(articleDTO.getImgUrl());
        
        // 6. 如果文章已审核通过，修改后需要重新审核
        if (ReviewStatus.APPROVED.name().equals(existingArticle.getReviewStatus())) {
            existingArticle.setReviewStatus(ReviewStatus.PENDING.name());
            existingArticle.setPublishTime(null);
            System.out.println("文章已修改，状态重置为待审核");
        }
        
        // 7. 保存更新
        this.updateById(existingArticle);
        
        return Result.success(existingArticle);
    }
    
    /**
     * 删除文章
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteArticle(Long id) {
        // 1. 查询文章
        Article article = this.getById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        
        // 2. 权限检查：只能删除自己的文章
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("请先登录");
        }
        
        if (!article.getAuthorId().equals(currentUserId)) {
            throw new RuntimeException("您只能删除自己的文章");
        }
        
        // 3. 删除数据库记录
        this.removeById(id);
        
        // 4. 删除对应文章的评论
        commentMapper.deleteByArticleId(id);
        
        return Result.success("删除成功");
    }
    
    /**
     * 查询文章列表（前台）
     * 仅返回已审核通过的文章
     */
    @Override
    public Page<ArticleVO> getArticleList(ArticleQueryDTO queryDTO) {
        // 1. 构建分页对象
        Page<Article> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        // 2. 构建查询条件
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询已审核通过的文章
        queryWrapper.eq(Article::getReviewStatus, ReviewStatus.APPROVED.name());
        
        // 分类筛选
        if (queryDTO.getCategoryId() != null) {
            queryWrapper.eq(Article::getCategoryId, queryDTO.getCategoryId());
        }
        
        // 关键词搜索
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                    .like(Article::getTitle, queryDTO.getKeyword())
                    .or()
                    .like(Article::getContent, queryDTO.getKeyword())
            );
        }
        
        // 排序
        if ("view_count".equals(queryDTO.getSortField())) {
            queryWrapper.orderByDesc(Article::getViewCount);
        } else {
            queryWrapper.orderByDesc(Article::getPublishTime);
        }
        
        // 3. 查询
        Page<Article> articlePage = this.page(page, queryWrapper);
        
        // 4. 转换为 VO
        return convertToVOPage(articlePage);
    }
    
    /**
     * 查询文章详情
     * 自动增加点击量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO getArticleDetail(Long id) {
        // 1. 查询文章
        Article article = this.getById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        
        // 2. 直接在数据库中增加点击量（原子操作）
        articleMapper.incrementViewCount(id);
        
        // 3. 转换为 VO
        ArticleVO vo = convertToVO(article);
        
        // 4. 设置最新的点击量（+1）
        vo.setViewCount(article.getViewCount() + 1);
        
        return vo;
    }

    
    /**
     * 查询我的文章列表
     */
    @Override
    public Page<ArticleVO> getMyArticles(ArticleQueryDTO queryDTO) {
        // 1. 获取当前用户ID
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("请先登录");
        }
        
        // 2. 构建分页对象
        Page<Article> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());

        // 3. 构建查询条件
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询当前用户的文章
        queryWrapper.eq(Article::getAuthorId, currentUserId);
        
        // 审核状态筛选
        if (queryDTO.getReviewStatus() != null && !queryDTO.getReviewStatus().trim().isEmpty()) {
            queryWrapper.eq(Article::getReviewStatus, queryDTO.getReviewStatus());
        }
        
        // 分类筛选
        if (queryDTO.getCategoryId() != null) {
            queryWrapper.eq(Article::getCategoryId, queryDTO.getCategoryId());
        }
        
        // 排序
        queryWrapper.orderByDesc(Article::getCreateTime);
        
        // 4. 查询
        Page<Article> articlePage = this.page(page, queryWrapper);
        
        // 5. 转换为 VO
        return convertToVOPage(articlePage);
    }
    
    /**
     * 查询所有文章（后台管理）
     */
    @Override
    public Page<ArticleVO> getAllArticles(ArticleQueryDTO queryDTO) {
        // 1. 构建分页对象
        Page<Article> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        // 2. 构建查询条件
        LambdaQueryWrapper<Article> queryWrapper = new LambdaQueryWrapper<>();
        
        // 审核状态筛选
        if (queryDTO.getReviewStatus() != null && !queryDTO.getReviewStatus().trim().isEmpty()) {
            queryWrapper.eq(Article::getReviewStatus, queryDTO.getReviewStatus());
        }
        
        // 作者筛选
        if (queryDTO.getAuthorId() != null) {
            queryWrapper.eq(Article::getAuthorId, queryDTO.getAuthorId());
        }
        
        // 分类筛选
        if (queryDTO.getCategoryId() != null) {
            queryWrapper.eq(Article::getCategoryId, queryDTO.getCategoryId());
        }
        
        // 关键词搜索
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                    .like(Article::getTitle, queryDTO.getKeyword())
                    .or()
                    .like(Article::getContent, queryDTO.getKeyword())
            );
        }
        
        // 排序
        queryWrapper.orderByDesc(Article::getCreateTime);
        
        // 3. 查询
        Page<Article> articlePage = this.page(page, queryWrapper);
        
        // 4. 转换为 VO
        return convertToVOPage(articlePage);
    }

    @Override
    public Integer getViewCount(Long id) {
        Article article = this.getById(id);
        if (article != null) {
            return article.getViewCount();
        }
        return 0;
    }

    /**
     * 转换为 VO 分页对象
     */
    private Page<ArticleVO> convertToVOPage(Page<Article> articlePage) {
        Page<ArticleVO> voPage = new Page<>(articlePage.getCurrent(), articlePage.getSize(), articlePage.getTotal());
        voPage.setRecords(articlePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        return voPage;
    }
    
    /**
     * 转换为 VO 对象
     */
    private ArticleVO convertToVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);
        
        // 查询作者信息
        User author = userMapper.selectById(article.getAuthorId());
        if (author != null) {
            vo.setAuthorName(author.getNickname() != null ? author.getNickname() : author.getUsername());
        }
        
        // 查询分类信息
        Category category = categoryMapper.selectById(article.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }
        
        // 设置审核状态描述
        if (ReviewStatus.PENDING.name().equals(article.getReviewStatus())) {
            vo.setReviewStatusDesc("待审核");
        } else if (ReviewStatus.APPROVED.name().equals(article.getReviewStatus())) {
            vo.setReviewStatusDesc("审核通过");
        } else if (ReviewStatus.REJECTED.name().equals(article.getReviewStatus())) {
            vo.setReviewStatusDesc("审核拒绝");
        }
        
        return vo;
    }
}
