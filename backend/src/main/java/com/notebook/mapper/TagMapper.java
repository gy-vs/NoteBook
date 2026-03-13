package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {
    
    @Select("SELECT t.*, " +
            "(SELECT COUNT(*) FROM note_tag nt " +
            "JOIN note n ON nt.note_id = n.id " +
            "WHERE nt.tag_id = t.id AND n.is_deleted = 0) as use_count " +
            "FROM tag t ORDER BY use_count DESC, t.id ASC")
    List<Tag> selectAllWithCount();
    
    @Select("SELECT t.* FROM tag t " +
            "JOIN note_tag nt ON t.id = nt.tag_id " +
            "WHERE nt.note_id = #{noteId}")
    List<Tag> selectByNoteId(Long noteId);
}
