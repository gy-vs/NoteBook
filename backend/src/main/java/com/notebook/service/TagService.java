package com.notebook.service;

import com.notebook.dto.TagDTO;
import com.notebook.entity.Tag;
import com.notebook.mapper.NoteTagMapper;
import com.notebook.mapper.TagMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TagService {
    
    private final TagMapper tagMapper;
    private final NoteTagMapper noteTagMapper;
    
    public TagService(TagMapper tagMapper, NoteTagMapper noteTagMapper) {
        this.tagMapper = tagMapper;
        this.noteTagMapper = noteTagMapper;
    }
    
    public List<Tag> listAll() {
        return tagMapper.selectAllWithCount();
    }
    
    public Tag getById(Long id) {
        return tagMapper.selectById(id);
    }
    
    public List<Tag> getByNoteId(Long noteId) {
        return tagMapper.selectByNoteId(noteId);
    }
    
    @Transactional
    public Tag create(TagDTO dto) {
        Tag tag = new Tag();
        tag.setName(dto.getName());
        tag.setColor(dto.getColor());
        tagMapper.insert(tag);
        return tag;
    }
    
    @Transactional
    public Tag update(Long id, TagDTO dto) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new IllegalArgumentException("标签不存在");
        }
        tag.setName(dto.getName());
        tag.setColor(dto.getColor());
        tagMapper.updateById(tag);
        return tag;
    }
    
    @Transactional
    public void delete(Long id) {
        tagMapper.deleteById(id);
    }
}
