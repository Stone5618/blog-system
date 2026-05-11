package com.blog.controller;

import com.blog.common.Result;
import com.blog.entity.Category;
import com.blog.vo.CategoryVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @PostMapping
    public Result<Long> create(@RequestBody Category category) {
        return Result.success("分类创建成功", 1L);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Category category) {
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<CategoryVO> getById(@PathVariable Long id) {
        return Result.success(null);
    }

    @GetMapping
    public Result<List<CategoryVO>> getList() {
        return Result.success(null);
    }

    @PutMapping("/sort/{id}")
    public Result<Void> updateSort(@PathVariable Long id, @RequestParam Integer sort) {
        return Result.success();
    }
}
