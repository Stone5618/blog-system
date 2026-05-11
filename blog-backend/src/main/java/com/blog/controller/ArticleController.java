package com.blog.controller;

import com.blog.common.Result;
import com.blog.dto.ArticleDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.vo.ArticleVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @PostMapping
    public Result<Long> create(@RequestBody ArticleDTO articleDTO) {
        return Result.success("文章创建成功", 1L);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ArticleDTO articleDTO) {
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<ArticleVO> getById(@PathVariable Long id) {
        return Result.success(null);
    }

    @GetMapping
    public Result<List<ArticleVO>> getList(ArticleQueryDTO queryDTO) {
        return Result.success(null);
    }

    @PutMapping("/top/{id}")
    public Result<Void> updateTopStatus(@PathVariable Long id, @RequestParam Integer isTop) {
        return Result.success();
    }

    @PutMapping("/recommend/{id}")
    public Result<Void> updateRecommendStatus(@PathVariable Long id, @RequestParam Integer isRecommend) {
        return Result.success();
    }

    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return Result.success();
    }
}
