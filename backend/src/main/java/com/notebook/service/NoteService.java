package com.notebook.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.common.PageResult;
import com.notebook.dto.NoteDTO;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.Note;
import com.notebook.entity.NoteTag;
import com.notebook.mapper.NoteMapper;
import com.notebook.mapper.NoteTagMapper;
import com.notebook.mapper.TagMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoteService {
    
    private final NoteMapper noteMapper;
    private final NoteTagMapper noteTagMapper;
    private final TagMapper tagMapper;
    
    public NoteService(NoteMapper noteMapper, NoteTagMapper noteTagMapper, TagMapper tagMapper) {
        this.noteMapper = noteMapper;
        this.noteTagMapper = noteTagMapper;
        this.tagMapper = tagMapper;
    }
    
    public PageResult<Note> list(NoteQueryDTO query) {
        Page<Note> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Note::getIsDeleted, false);
        
        if (query.getCategoryId() != null) {
            wrapper.eq(Note::getCategoryId, query.getCategoryId());
        }
        if (query.getIsPinned() != null) {
            wrapper.eq(Note::getIsPinned, query.getIsPinned());
        }
        if (query.getIsFavorited() != null) {
            wrapper.eq(Note::getIsFavorited, query.getIsFavorited());
        }
        if (query.getIsArchived() != null) {
            wrapper.eq(Note::getIsArchived, query.getIsArchived());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Note::getTitle, query.getKeyword())
                    .or().like(Note::getContent, query.getKeyword()));
        }
        if (query.getTagId() != null) {
            wrapper.inSql(Note::getId, 
                "SELECT note_id FROM note_tag WHERE tag_id = " + query.getTagId());
        }
        
        String sortColumn = "updated_at";
        if ("createdAt".equals(query.getSortBy())) {
            sortColumn = "created_at";
        }
        
        boolean isAsc = "asc".equalsIgnoreCase(query.getSortOrder());
        wrapper.last("ORDER BY is_pinned DESC, " + sortColumn + (isAsc ? " ASC" : " DESC"));
        
        IPage<Note> result = noteMapper.selectPage(page, wrapper);
        
        result.getRecords().forEach(note -> {
            note.setTags(tagMapper.selectByNoteId(note.getId()));
        });
        
        return PageResult.of(result.getRecords(), result.getTotal(), 
                result.getCurrent(), result.getSize());
    }
    
    public Note getById(Long id) {
        Note note = noteMapper.selectDetailById(id);
        if (note != null) {
            note.setTags(tagMapper.selectByNoteId(id));
        }
        return note;
    }
    
    @Transactional
    public Note create(NoteDTO dto) {
        Note note = new Note();
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setCategoryId(dto.getCategoryId());
        note.setIsPinned(false);
        note.setIsFavorited(false);
        note.setIsArchived(false);
        note.setIsDeleted(false);
        noteMapper.insert(note);
        
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            saveTags(note.getId(), dto.getTagIds());
        }
        
        note.setTags(tagMapper.selectByNoteId(note.getId()));
        return note;
    }
    
    @Transactional
    public Note update(Long id, NoteDTO dto) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setCategoryId(dto.getCategoryId());
        noteMapper.updateById(note);
        
        noteTagMapper.deleteByNoteId(id);
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            saveTags(id, dto.getTagIds());
        }
        
        note.setTags(tagMapper.selectByNoteId(id));
        return note;
    }
    
    private void saveTags(Long noteId, List<Long> tagIds) {
        for (Long tagId : tagIds) {
            NoteTag noteTag = new NoteTag();
            noteTag.setNoteId(noteId);
            noteTag.setTagId(tagId);
            noteTagMapper.insert(noteTag);
        }
    }
    
    @Transactional
    public void delete(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        note.setIsDeleted(true);
        note.setDeletedAt(LocalDateTime.now());
        noteMapper.updateById(note);
    }
    
    @Transactional
    public void batchDelete(List<Long> ids) {
        ids.forEach(this::delete);
    }
    
    @Transactional
    public Note togglePin(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        note.setIsPinned(!note.getIsPinned());
        noteMapper.updateById(note);
        return note;
    }
    
    @Transactional
    public Note toggleFavorite(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        note.setIsFavorited(!note.getIsFavorited());
        noteMapper.updateById(note);
        return note;
    }
    
    @Transactional
    public Note toggleArchive(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        note.setIsArchived(!note.getIsArchived());
        noteMapper.updateById(note);
        return note;
    }
    
    @Transactional
    public void moveCategory(Long id, Long categoryId) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        note.setCategoryId(categoryId);
        noteMapper.updateById(note);
    }
    
    @Transactional
    public void batchMoveCategory(List<Long> ids, Long categoryId) {
        ids.forEach(id -> moveCategory(id, categoryId));
    }
    
    @Transactional
    public void batchArchive(List<Long> ids) {
        ids.forEach(id -> {
            Note note = noteMapper.selectById(id);
            if (note != null) {
                note.setIsArchived(true);
                noteMapper.updateById(note);
            }
        });
    }
    
    @Transactional
    public Note togglePrivate(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null) {
            throw new IllegalArgumentException("笔记不存在");
        }
        note.setIsPrivate(!note.getIsPrivate());
        noteMapper.updateById(note);
        return note;
    }
    
    public PageResult<Note> listPrivate(NoteQueryDTO query) {
        Page<Note> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Note::getIsDeleted, false)
               .eq(Note::getIsPrivate, true)
               .eq(Note::getIsArchived, false);
        
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Note::getTitle, query.getKeyword())
                    .or().like(Note::getContent, query.getKeyword()));
        }
        
        String sortColumn = "updated_at";
        if ("createdAt".equals(query.getSortBy())) {
            sortColumn = "created_at";
        }
        
        boolean isAsc = "asc".equalsIgnoreCase(query.getSortOrder());
        wrapper.last("ORDER BY is_pinned DESC, " + sortColumn + (isAsc ? " ASC" : " DESC"));
        
        IPage<Note> result = noteMapper.selectPage(page, wrapper);
        
        result.getRecords().forEach(note -> {
            note.setTags(tagMapper.selectByNoteId(note.getId()));
        });
        
        return PageResult.of(result.getRecords(), result.getTotal(), 
                result.getCurrent(), result.getSize());
    }
    
    @Transactional
    public void clearAllPrivate() {
        LambdaUpdateWrapper<Note> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Note::getIsPrivate, true)
               .eq(Note::getIsDeleted, false)
               .set(Note::getIsPrivate, false);
        noteMapper.update(null, wrapper);
    }
}
