package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.entity.Note;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface NoteMapper extends BaseMapper<Note> {
    
    @Select("SELECT n.*, c.name as category_name, c.color as category_color " +
            "FROM note n " +
            "LEFT JOIN category c ON n.category_id = c.id " +
            "WHERE n.id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "category.name", column = "category_name"),
            @Result(property = "category.color", column = "category_color")
    })
    Note selectDetailById(Long id);
    
    @Select("SELECT COUNT(*) FROM note WHERE is_deleted = 0 AND is_private = 0")
    Integer countTotal();
    
    @Select("SELECT COUNT(*) FROM note WHERE is_deleted = 0 AND is_private = 0 AND is_favorited = 1")
    Integer countFavorited();
    
    @Select("SELECT COUNT(*) FROM note WHERE is_deleted = 0 AND is_private = 0 AND is_archived = 1")
    Integer countArchived();
    
    @Select("SELECT COUNT(*) FROM note WHERE is_deleted = 1")
    Integer countDeleted();
    
    @Select("SELECT COUNT(*) FROM note WHERE is_deleted = 0 AND is_private = 0 AND strftime('%Y-%m-%d', created_at) = strftime('%Y-%m-%d', 'now', 'localtime')")
    Integer countTodayCreated();
    
    @Select("SELECT COUNT(*) FROM note WHERE is_deleted = 0 AND is_private = 0 AND strftime('%Y-%m-%d', updated_at) = strftime('%Y-%m-%d', 'now', 'localtime')")
    Integer countTodayUpdated();
    
    @Select("SELECT category_id, COUNT(*) as count FROM note " +
            "WHERE is_deleted = 0 AND is_private = 0 AND category_id IS NOT NULL " +
            "GROUP BY category_id")
    List<Map<String, Object>> countByCategory();
    
    @Select("SELECT strftime('%Y-%m-%d', created_at) as date, COUNT(*) as count FROM note " +
            "WHERE is_deleted = 0 AND is_private = 0 AND strftime('%Y-%m-%d', created_at) >= #{startDate} " +
            "GROUP BY strftime('%Y-%m-%d', created_at) ORDER BY date ASC")
    List<Map<String, Object>> countByDateRange(@Param("startDate") String startDate);
    
    @Select("SELECT COUNT(*) FROM note WHERE is_deleted = 0 AND is_private = 1")
    Integer countPrivate();
}
