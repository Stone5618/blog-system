package com.blog.controller;

import com.blog.common.Result;
import com.blog.entity.Comment;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @PostMapping
    public Result<Long> create(@RequestBody Comment comment) {
        return Result.success("评论创建成功", 1L);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Comment comment) {
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Comment> getById(@PathVariable Long id) {
        return Result.success(null);
    }

    @GetMapping("/article/{articleId}")
    public Result<List<Comment>> getByArticleId(@PathVariable Long articleId) {
        return Result.success(null);
    }

    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return Result.success();
    }
}
