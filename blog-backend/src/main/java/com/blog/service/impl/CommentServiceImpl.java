package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.Comment;
import com.blog.mapper.CommentMapper;
import com.blog.service.CommentService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment createComment(Comment comment, Long userId) {
        comment.setUserId(userId);
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        comment.setParentId(0L);
        
        commentMapper.insert(comment);
        return comment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment replyComment(Comment comment, Long userId) {
        Comment parentComment = commentMapper.selectById(comment.getParentId());
        if (parentComment == null) {
            throw new RuntimeException("父评论不存在");
        }

        comment.setUserId(userId);
        comment.setArticleId(parentComment.getArticleId());
        comment.setStatus(1);
        comment.setCreateTime(LocalDateTime.now());
        
        commentMapper.insert(comment);
        return comment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment updateComment(Comment comment, Long userId) {
        Comment existingComment = commentMapper.selectById(comment.getId());
        if (existingComment == null) {
            throw new RuntimeException("评论不存在");
        }

        if (!existingComment.getUserId().equals(userId)) {
            throw new RuntimeException("无权限修改此评论");
        }

        if (StringUtils.hasText(comment.getContent())) {
            existingComment.setContent(comment.getContent());
        }
        if (comment.getStatus() != null) {
            existingComment.setStatus(comment.getStatus());
        }

        commentMapper.updateById(existingComment);
        return existingComment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Long id, Long userId) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除此评论");
        }

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, id);
        commentMapper.delete(wrapper);

        return commentMapper.deleteById(id) > 0;
    }

    @Override
    public Comment getCommentById(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        return comment;
    }

    @Override
    public PageInfo<Comment> getCommentsByArticleId(Long articleId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getArticleId, articleId)
                .eq(Comment::getParentId, 0L)
                .eq(Comment::getStatus, 1)
                .orderByDesc(Comment::getCreateTime);

        List<Comment> comments = commentMapper.selectList(wrapper);
        
        for (Comment comment : comments) {
            List<Comment> replies = getRepliesByParentId(comment.getId());
            if (!replies.isEmpty()) {
            }
        }

        return new PageInfo<>(comments);
    }

    @Override
    public List<Comment> getCommentsByUserId(Long userId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getUserId, userId)
                .orderByDesc(Comment::getCreateTime);

        return commentMapper.selectList(wrapper);
    }

    @Override
    public List<Comment> getRepliesByParentId(Long parentId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, parentId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreateTime);

        return commentMapper.selectList(wrapper);
    }

    @Override
    public int getCommentCountByArticleId(Long articleId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getArticleId, articleId)
                .eq(Comment::getStatus, 1);

        Long count = commentMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }
}
