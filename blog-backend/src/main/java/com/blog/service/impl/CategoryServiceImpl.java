package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.service.CategoryService;
import com.blog.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public CategoryVO createCategory(Category category) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getName, category.getName());
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("分类名称已存在");
        }

        if (StringUtils.hasText(category.getSlug())) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getSlug, category.getSlug());
            if (categoryMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("分类别名已存在");
            }
        }

        category.setCreateTime(LocalDateTime.now());
        categoryMapper.insert(category);
        return convertToVO(category);
    }

    @Override
    public CategoryVO updateCategory(Category category) {
        Category existingCategory = categoryMapper.selectById(category.getId());
        if (existingCategory == null) {
            throw new RuntimeException("分类不存在");
        }

        if (StringUtils.hasText(category.getName()) && !category.getName().equals(existingCategory.getName())) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getName, category.getName())
                    .ne(Category::getId, category.getId());
            if (categoryMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("分类名称已存在");
            }
            existingCategory.setName(category.getName());
        }

        if (StringUtils.hasText(category.getSlug()) && !category.getSlug().equals(existingCategory.getSlug())) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getSlug, category.getSlug())
                    .ne(Category::getId, category.getId());
            if (categoryMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("分类别名已存在");
            }
            existingCategory.setSlug(category.getSlug());
        }

        if (StringUtils.hasText(category.getDescription())) {
            existingCategory.setDescription(category.getDescription());
        }
        if (category.getSort() != null) {
            existingCategory.setSort(category.getSort());
        }

        categoryMapper.updateById(existingCategory);
        return convertToVO(existingCategory);
    }

    @Override
    public boolean deleteCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getCategoryId, id);
        if (articleMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该分类下存在文章，无法删除");
        }

        return categoryMapper.deleteById(id) > 0;
    }

    @Override
    public CategoryVO getCategoryById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        return convertToVO(category);
    }

    @Override
    public CategoryVO getCategoryBySlug(String slug) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getSlug, slug);
        Category category = categoryMapper.selectOne(wrapper);

        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        return convertToVO(category);
    }

    @Override
    public List<CategoryVO> getAllCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort)
                .orderByDesc(Category::getCreateTime);

        List<Category> categories = categoryMapper.selectList(wrapper);
        return categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryVO> getCategoryListWithArticleCount() {
        List<CategoryVO> categories = getAllCategories();
        
        for (CategoryVO category : categories) {
            LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Article::getCategoryId, category.getId())
                    .eq(Article::getStatus, 1);
            Long count = articleMapper.selectCount(wrapper);
            category.setArticleCount(count.intValue());
        }
        
        return categories;
    }

    private CategoryVO convertToVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getCategoryId, category.getId())
                .eq(Article::getStatus, 1);
        Long count = articleMapper.selectCount(wrapper);
        vo.setArticleCount(count.intValue());
        
        return vo;
    }
}
