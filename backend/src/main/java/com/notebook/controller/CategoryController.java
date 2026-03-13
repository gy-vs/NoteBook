package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.dto.CategoryDTO;
import com.notebook.entity.Category;
import com.notebook.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    @GetMapping
    public Result<List<Category>> list() {
        return Result.success(categoryService.listAll());
    }
    
    @GetMapping("/{id}")
    public Result<Category> get(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        if (category == null) {
            return Result.error(404, "分类不存在");
        }
        return Result.success(category);
    }
    
    @PostMapping
    public Result<Category> create(@Valid @RequestBody CategoryDTO dto) {
        return Result.success("创建成功", categoryService.create(dto));
    }
    
    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        return Result.success("更新成功", categoryService.update(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success("删除成功", null);
    }
    
    @PutMapping("/sort")
    public Result<Void> sort(@RequestBody List<Long> ids) {
        categoryService.updateSort(ids);
        return Result.success("排序成功", null);
    }
}
