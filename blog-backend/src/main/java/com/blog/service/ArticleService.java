package com.blog.service;

import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.vo.ArticleVO;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface ArticleService {
    ArticleVO createArticle(ArticleDTO articleDTO, Long userId);

    ArticleVO updateArticle(ArticleDTO articleDTO, Long userId);

    boolean deleteArticle(Long id, Long userId);

    ArticleVO getArticleById(Long id);

    PageInfo<ArticleVO> getArticleList(ArticleQueryDTO queryDTO);

    PageInfo<ArticleVO> getArticlesByCategory(Long categoryId, Integer pageNum, Integer pageSize);

    PageInfo<ArticleVO> getArticlesByTag(Long tagId, Integer pageNum, Integer pageSize);

    PageInfo<ArticleVO> searchArticles(String keyword, Integer pageNum, Integer pageSize);

    boolean increaseViewCount(Long id);

    List<ArticleVO> getTopArticles(Integer limit);

    List<ArticleVO> getRecommendArticles(Long articleId, Integer limit);
}
