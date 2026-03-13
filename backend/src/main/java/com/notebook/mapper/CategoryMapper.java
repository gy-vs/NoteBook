package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    
    @Select("SELECT c.*, " +
            "(SELECT COUNT(*) FROM note n WHERE n.category_id = c.id AND n.is_deleted = 0) as note_count " +
            "FROM category c ORDER BY c.sort_order ASC, c.id ASC")
    List<Category> selectAllWithCount();
}
