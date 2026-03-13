package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.NoteTag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface NoteTagMapper extends BaseMapper<NoteTag> {
    
    @Delete("DELETE FROM note_tag WHERE note_id = #{noteId}")
    int deleteByNoteId(Long noteId);
    
    @Select("SELECT tag_id, COUNT(*) as count FROM note_tag " +
            "JOIN note n ON note_tag.note_id = n.id " +
            "WHERE n.is_deleted = 0 " +
            "GROUP BY tag_id ORDER BY count DESC")
    List<Map<String, Object>> countByTag();
}
