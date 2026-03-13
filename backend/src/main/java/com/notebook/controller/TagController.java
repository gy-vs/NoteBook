package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.dto.TagDTO;
import com.notebook.entity.Tag;
import com.notebook.service.TagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    
    private final TagService tagService;
    
    public TagController(TagService tagService) {
        this.tagService = tagService;
    }
    
    @GetMapping
    public Result<List<Tag>> list() {
        return Result.success(tagService.listAll());
    }
    
    @GetMapping("/{id}")
    public Result<Tag> get(@PathVariable Long id) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            return Result.error(404, "标签不存在");
        }
        return Result.success(tag);
    }
    
    @PostMapping
    public Result<Tag> create(@Valid @RequestBody TagDTO dto) {
        return Result.success("创建成功", tagService.create(dto));
    }
    
    @PutMapping("/{id}")
    public Result<Tag> update(@PathVariable Long id, @Valid @RequestBody TagDTO dto) {
        return Result.success("更新成功", tagService.update(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tagService.delete(id);
        return Result.success("删除成功", null);
    }
}
