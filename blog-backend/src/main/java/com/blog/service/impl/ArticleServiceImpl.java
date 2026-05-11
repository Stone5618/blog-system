package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.entity.ArticleTag;
import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.entity.User;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.ArticleTagMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.TagMapper;
import com.blog.mapper.UserMapper;
import com.blog.service.ArticleService;
import com.blog.vo.ArticleVO;
import com.blog.vo.TagVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleTagMapper articleTagMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO createArticle(ArticleDTO articleDTO, Long userId) {
        Article article = new Article();
        article.setTitle(articleDTO.getTitle());
        article.setContent(articleDTO.getContent());
        article.setSummary(articleDTO.getSummary());
        article.setCoverImage(articleDTO.getCoverImage());
        article.setCategoryId(articleDTO.getCategoryId());
        article.setUserId(userId);
        article.setViewCount(0);
        article.setIsTop(articleDTO.getIsTop() != null ? articleDTO.getIsTop() : 0);
        article.setIsRecommend(articleDTO.getIsRecommend() != null ? articleDTO.getIsRecommend() : 0);
        article.setStatus(articleDTO.getStatus() != null ? articleDTO.getStatus() : 1);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());

        articleMapper.insert(article);

        if (articleDTO.getTagIds() != null && !articleDTO.getTagIds().isEmpty()) {
            saveArticleTags(article.getId(), articleDTO.getTagIds());
        }

        return getArticleById(article.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO updateArticle(ArticleDTO articleDTO, Long userId) {
        Article article = articleMapper.selectById(articleDTO.getId());
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }

        if (!article.getUserId().equals(userId)) {
            throw new RuntimeException("无权限修改此文章");
        }

        if (StringUtils.hasText(articleDTO.getTitle())) {
            article.setTitle(articleDTO.getTitle());
        }
        if (StringUtils.hasText(articleDTO.getContent())) {
            article.setContent(articleDTO.getContent());
        }
        if (StringUtils.hasText(articleDTO.getSummary())) {
            article.setSummary(articleDTO.getSummary());
        }
        if (StringUtils.hasText(articleDTO.getCoverImage())) {
            article.setCoverImage(articleDTO.getCoverImage());
        }
        if (articleDTO.getCategoryId() != null) {
            article.setCategoryId(articleDTO.getCategoryId());
        }
        if (articleDTO.getIsTop() != null) {
            article.setIsTop(articleDTO.getIsTop());
        }
        if (articleDTO.getIsRecommend() != null) {
            article.setIsRecommend(articleDTO.getIsRecommend());
        }
        if (articleDTO.getStatus() != null) {
            article.setStatus(articleDTO.getStatus());
        }
        article.setUpdateTime(LocalDateTime.now());

        articleMapper.updateById(article);

        if (articleDTO.getTagIds() != null) {
            LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ArticleTag::getArticleId, article.getId());
            articleTagMapper.delete(wrapper);
            saveArticleTags(article.getId(), articleDTO.getTagIds());
        }

        return getArticleById(article.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteArticle(Long id, Long userId) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }

        if (!article.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除此文章");
        }

        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getArticleId, id);
        articleTagMapper.delete(wrapper);

        return articleMapper.deleteById(id) > 0;
    }

    @Override
    public ArticleVO getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        return convertToVO(article);
    }

    @Override
    public PageInfo<ArticleVO> getArticleList(ArticleQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Article::getCategoryId, queryDTO.getCategoryId());
        }
        if (queryDTO.getTagId() != null) {
            wrapper.eq(Article::getCategoryId, queryDTO.getTagId());
        }
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(Article::getTitle, queryDTO.getKeyword())
                    .or().like(Article::getContent, queryDTO.getKeyword()));
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Article::getStatus, queryDTO.getStatus());
        }
        
        wrapper.orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getCreateTime);

        List<Article> articles = articleMapper.selectList(wrapper);
        List<ArticleVO> voList = articles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageInfo<Article> pageInfo = new PageInfo<>(articles);
        PageInfo<ArticleVO> result = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, result);
        result.setList(voList);
        
        return result;
    }

    @Override
    public PageInfo<ArticleVO> getArticlesByCategory(Long categoryId, Integer pageNum, Integer pageSize) {
        ArticleQueryDTO queryDTO = new ArticleQueryDTO();
        queryDTO.setCategoryId(categoryId);
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setStatus(1);
        return getArticleList(queryDTO);
    }

    @Override
    public PageInfo<ArticleVO> getArticlesByTag(Long tagId, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getTagId, tagId);
        List<ArticleTag> articleTags = articleTagMapper.selectList(wrapper);
        
        if (articleTags.isEmpty()) {
            PageInfo<ArticleVO> result = new PageInfo<>();
            result.setList(new ArrayList<>());
            return result;
        }
        
        List<Long> articleIds = articleTags.stream()
                .map(ArticleTag::getArticleId)
                .collect(Collectors.toList());
        
        PageHelper.startPage(pageNum, pageSize);
        LambdaQueryWrapper<Article> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.in(Article::getId, articleIds)
                .eq(Article::getStatus, 1)
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getCreateTime);
        
        List<Article> articles = articleMapper.selectList(wrapper2);
        List<ArticleVO> voList = articles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageInfo<Article> pageInfo = new PageInfo<>(articles);
        PageInfo<ArticleVO> result = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, result);
        result.setList(voList);
        
        return result;
    }

    @Override
    public PageInfo<ArticleVO> searchArticles(String keyword, Integer pageNum, Integer pageSize) {
        ArticleQueryDTO queryDTO = new ArticleQueryDTO();
        queryDTO.setKeyword(keyword);
        queryDTO.setPageNum(pageNum);
        queryDTO.setPageSize(pageSize);
        queryDTO.setStatus(1);
        return getArticleList(queryDTO);
    }

    @Override
    public boolean increaseViewCount(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            return false;
        }
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);
        return true;
    }

    @Override
    public List<ArticleVO> getTopArticles(Integer limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1)
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getViewCount)
                .orderByDesc(Article::getCreateTime)
                .last("LIMIT " + limit);

        List<Article> articles = articleMapper.selectList(wrapper);
        return articles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ArticleVO> getRecommendArticles(Long articleId, Integer limit) {
        Article article = articleMapper.selectById(articleId);
        if (article == null || article.getCategoryId() == null) {
            return getTopArticles(limit);
        }

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getCategoryId, article.getCategoryId())
                .ne(Article::getId, articleId)
                .eq(Article::getStatus, 1)
                .orderByDesc(Article::getIsRecommend)
                .orderByDesc(Article::getViewCount)
                .orderByDesc(Article::getCreateTime)
                .last("LIMIT " + limit);

        List<Article> articles = articleMapper.selectList(wrapper);
        return articles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private void saveArticleTags(Long articleId, List<Long> tagIds) {
        for (Long tagId : tagIds) {
            ArticleTag articleTag = new ArticleTag();
            articleTag.setArticleId(articleId);
            articleTag.setTagId(tagId);
            articleTagMapper.insert(articleTag);
        }
    }

    private ArticleVO convertToVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);

        Category category = categoryMapper.selectById(article.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        User user = userMapper.selectById(article.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
        }

        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getArticleId, article.getId());
        List<ArticleTag> articleTags = articleTagMapper.selectList(wrapper);
        
        List<TagVO> tagVOs = new ArrayList<>();
        if (!articleTags.isEmpty()) {
            List<Long> tagIds = articleTags.stream()
                    .map(ArticleTag::getTagId)
                    .collect(Collectors.toList());
            
            List<Tag> tags = tagMapper.selectBatchIds(tagIds);
            for (Tag tag : tags) {
                TagVO tagVO = new TagVO();
                BeanUtils.copyProperties(tag, tagVO);
                tagVOs.add(tagVO);
            }
        }
        vo.setTags(tagVOs);

        return vo;
    }
}
