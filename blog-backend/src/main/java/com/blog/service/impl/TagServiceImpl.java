package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.ArticleTag;
import com.blog.entity.Tag;
import com.blog.mapper.ArticleTagMapper;
import com.blog.mapper.TagMapper;
import com.blog.service.TagService;
import com.blog.vo.TagVO;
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
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private ArticleTagMapper articleTagMapper;

    @Override
    public TagVO createTag(Tag tag) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getName, tag.getName());
        if (tagMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("标签名称已存在");
        }

        if (StringUtils.hasText(tag.getSlug())) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getSlug, tag.getSlug());
            if (tagMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("标签别名已存在");
            }
        }

        tag.setCreateTime(LocalDateTime.now());
        tagMapper.insert(tag);
        return convertToVO(tag);
    }

    @Override
    public TagVO updateTag(Tag tag) {
        Tag existingTag = tagMapper.selectById(tag.getId());
        if (existingTag == null) {
            throw new RuntimeException("标签不存在");
        }

        if (StringUtils.hasText(tag.getName()) && !tag.getName().equals(existingTag.getName())) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getName, tag.getName())
                    .ne(Tag::getId, tag.getId());
            if (tagMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("标签名称已存在");
            }
            existingTag.setName(tag.getName());
        }

        if (StringUtils.hasText(tag.getSlug()) && !tag.getSlug().equals(existingTag.getSlug())) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getSlug, tag.getSlug())
                    .ne(Tag::getId, tag.getId());
            if (tagMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("标签别名已存在");
            }
            existingTag.setSlug(tag.getSlug());
        }

        if (StringUtils.hasText(tag.getColor())) {
            existingTag.setColor(tag.getColor());
        }

        tagMapper.updateById(existingTag);
        return convertToVO(existingTag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }

        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getTagId, id);
        articleTagMapper.delete(wrapper);

        return tagMapper.deleteById(id) > 0;
    }

    @Override
    public TagVO getTagById(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }
        return convertToVO(tag);
    }

    @Override
    public TagVO getTagBySlug(String slug) {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getSlug, slug);
        Tag tag = tagMapper.selectOne(wrapper);

        if (tag == null) {
            throw new RuntimeException("标签不存在");
        }
        return convertToVO(tag);
    }

    @Override
    public List<TagVO> getAllTags() {
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Tag::getCreateTime);

        List<Tag> tags = tagMapper.selectList(wrapper);
        return tags.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TagVO> getTagsByArticleId(Long articleId) {
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTag::getArticleId, articleId);
        List<ArticleTag> articleTags = articleTagMapper.selectList(wrapper);

        if (articleTags.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> tagIds = articleTags.stream()
                .map(ArticleTag::getTagId)
                .collect(Collectors.toList());

        List<Tag> tags = tagMapper.selectBatchIds(tagIds);
        return tags.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TagVO> getPopularTags(Integer limit) {
        LambdaQueryWrapper<ArticleTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.groupBy(ArticleTag::getTagId)
                .orderByDesc(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ArticleTag>()
                        .select("tag_id, COUNT(*) as count")
                        .last("GROUP BY tag_id ORDER BY count DESC LIMIT " + limit));

        List<ArticleTag> articleTags = articleTagMapper.selectList(wrapper);

        if (articleTags.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> tagIds = articleTags.stream()
                .map(ArticleTag::getTagId)
                .collect(Collectors.toList());

        List<Tag> tags = tagMapper.selectBatchIds(tagIds);
        return tags.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private TagVO convertToVO(Tag tag) {
        TagVO vo = new TagVO();
        BeanUtils.copyProperties(tag, vo);
        return vo;
    }
}
