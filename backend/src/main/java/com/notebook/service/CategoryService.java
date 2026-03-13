package com.notebook.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.notebook.dto.CategoryDTO;
import com.notebook.entity.Category;
import com.notebook.mapper.CategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    
    private final CategoryMapper categoryMapper;
    
    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }
    
    public List<Category> listAll() {
        return categoryMapper.selectAllWithCount();
    }
    
    public Category getById(Long id) {
        return categoryMapper.selectById(id);
    }
    
    @Transactional
    public Category create(CategoryDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());
        category.setColor(dto.getColor());
        category.setIcon(dto.getIcon());
        category.setSortOrder(dto.getSortOrder());
        categoryMapper.insert(category);
        return category;
    }
    
    @Transactional
    public Category update(Long id, CategoryDTO dto) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new IllegalArgumentException("分类不存在");
        }
        category.setName(dto.getName());
        category.setColor(dto.getColor());
        category.setIcon(dto.getIcon());
        category.setSortOrder(dto.getSortOrder());
        categoryMapper.updateById(category);
        return category;
    }
    
    @Transactional
    public void delete(Long id) {
        if (id == 1L) {
            throw new IllegalArgumentException("默认分类不能删除");
        }
        categoryMapper.deleteById(id);
    }
    
    @Transactional
    public void updateSort(List<Long> ids) {
        for (int i = 0; i < ids.size(); i++) {
            Category category = new Category();
            category.setId(ids.get(i));
            category.setSortOrder(i);
            categoryMapper.updateById(category);
        }
    }
}
