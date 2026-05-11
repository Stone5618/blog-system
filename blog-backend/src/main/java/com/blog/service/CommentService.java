package com.blog.service;

import com.blog.entity.Comment;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface CommentService {
    Comment createComment(Comment comment, Long userId);

    Comment replyComment(Comment comment, Long userId);

    Comment updateComment(Comment comment, Long userId);

    boolean deleteComment(Long id, Long userId);

    Comment getCommentById(Long id);

    PageInfo<Comment> getCommentsByArticleId(Long articleId, Integer pageNum, Integer pageSize);

    List<Comment> getCommentsByUserId(Long userId);

    List<Comment> getRepliesByParentId(Long parentId);

    int getCommentCountByArticleId(Long articleId);
}
