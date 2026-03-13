package com.notebook.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.notebook.entity.Note;
import com.notebook.mapper.NoteMapper;
import com.notebook.mapper.NoteTagMapper;
import com.notebook.mapper.TagMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrashService {
    
    private final NoteMapper noteMapper;
    private final NoteTagMapper noteTagMapper;
    private final TagMapper tagMapper;
    
    public TrashService(NoteMapper noteMapper, NoteTagMapper noteTagMapper, TagMapper tagMapper) {
        this.noteMapper = noteMapper;
        this.noteTagMapper = noteTagMapper;
        this.tagMapper = tagMapper;
    }
    
    public List<Note> list() {
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Note::getIsDeleted, true)
               .orderByDesc(Note::getDeletedAt);
        List<Note> notes = noteMapper.selectList(wrapper);
        notes.forEach(note -> note.setTags(tagMapper.selectByNoteId(note.getId())));
        return notes;
    }
    
    @Transactional
    public Note restore(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        if (!note.getIsDeleted()) {
            throw new IllegalArgumentException("笔记不在回收站中");
        }
        note.setIsDeleted(false);
        note.setDeletedAt(null);
        noteMapper.updateById(note);
        return note;
    }
    
    @Transactional
    public void permanentDelete(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        noteTagMapper.deleteByNoteId(id);
        noteMapper.deleteById(id);
    }
    
    @Transactional
    public void clear() {
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Note::getIsDeleted, true);
        List<Note> notes = noteMapper.selectList(wrapper);
        for (Note note : notes) {
            noteTagMapper.deleteByNoteId(note.getId());
            noteMapper.deleteById(note.getId());
        }
    }
}
