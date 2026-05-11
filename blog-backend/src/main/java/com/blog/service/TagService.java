package com.blog.service;

import com.blog.entity.Tag;
import com.blog.vo.TagVO;

import java.util.List;

public interface TagService {
    TagVO createTag(Tag tag);

    TagVO updateTag(Tag tag);

    boolean deleteTag(Long id);

    TagVO getTagById(Long id);

    TagVO getTagBySlug(String slug);

    List<TagVO> getAllTags();

    List<TagVO> getTagsByArticleId(Long articleId);

    List<TagVO> getPopularTags(Integer limit);
}
