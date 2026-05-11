package com.blog.controller;

import com.blog.common.Result;
import com.blog.entity.Tag;
import com.blog.vo.TagVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    @PostMapping
    public Result<Long> create(@RequestBody Tag tag) {
        return Result.success("标签创建成功", 1L);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Tag tag) {
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<TagVO> getById(@PathVariable Long id) {
        return Result.success(null);
    }

    @GetMapping
    public Result<List<TagVO>> getList() {
        return Result.success(null);
    }
}
