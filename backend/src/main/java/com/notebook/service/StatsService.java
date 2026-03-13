package com.notebook.service;

import com.notebook.entity.Category;
import com.notebook.entity.Tag;
import com.notebook.mapper.CategoryMapper;
import com.notebook.mapper.NoteMapper;
import com.notebook.mapper.NoteTagMapper;
import com.notebook.mapper.TagMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatsService {
    
    private final NoteMapper noteMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final NoteTagMapper noteTagMapper;
    
    public StatsService(NoteMapper noteMapper, CategoryMapper categoryMapper, 
                        TagMapper tagMapper, NoteTagMapper noteTagMapper) {
        this.noteMapper = noteMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.noteTagMapper = noteTagMapper;
    }
    
    public Map<String, Object> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", noteMapper.countTotal());
        stats.put("favorited", noteMapper.countFavorited());
        stats.put("archived", noteMapper.countArchived());
        stats.put("deleted", noteMapper.countDeleted());
        stats.put("todayCreated", noteMapper.countTodayCreated());
        stats.put("todayUpdated", noteMapper.countTodayUpdated());
        stats.put("private", noteMapper.countPrivate());
        return stats;
    }
    
    public List<Map<String, Object>> getCategoryStats() {
        List<Map<String, Object>> counts = noteMapper.countByCategory();
        List<Category> categories = categoryMapper.selectList(null);
        Map<Long, Category> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, c -> c));
        
        return counts.stream().map(item -> {
            Map<String, Object> result = new HashMap<>();
            Long categoryId = ((Number) item.get("category_id")).longValue();
            Category category = categoryMap.get(categoryId);
            result.put("id", categoryId);
            result.put("name", category != null ? category.getName() : "未知分类");
            result.put("color", category != null ? category.getColor() : "#6366F1");
            result.put("count", item.get("count"));
            return result;
        }).collect(Collectors.toList());
    }
    
    public List<Map<String, Object>> getTagStats() {
        List<Map<String, Object>> counts = noteTagMapper.countByTag();
        List<Tag> tags = tagMapper.selectList(null);
        Map<Long, Tag> tagMap = tags.stream()
                .collect(Collectors.toMap(Tag::getId, t -> t));
        
        return counts.stream().map(item -> {
            Map<String, Object> result = new HashMap<>();
            Long tagId = ((Number) item.get("tag_id")).longValue();
            Tag tag = tagMap.get(tagId);
            result.put("id", tagId);
            result.put("name", tag != null ? tag.getName() : "未知标签");
            result.put("color", tag != null ? tag.getColor() : "#6366F1");
            result.put("count", item.get("count"));
            return result;
        }).collect(Collectors.toList());
    }
    
    public List<Map<String, Object>> getTrend(int days) {
        java.time.LocalDate startDate = java.time.LocalDate.now().minusDays(days);
        return noteMapper.countByDateRange(startDate.toString());
    }
}
