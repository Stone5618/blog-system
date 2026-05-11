package com.blog.service;

import com.blog.entity.Category;
import com.blog.vo.CategoryVO;

import java.util.List;

public interface CategoryService {
    CategoryVO createCategory(Category category);

    CategoryVO updateCategory(Category category);

    boolean deleteCategory(Long id);

    CategoryVO getCategoryById(Long id);

    CategoryVO getCategoryBySlug(String slug);

    List<CategoryVO> getAllCategories();

    List<CategoryVO> getCategoryListWithArticleCount();
}
