package com.notebook.controller;

import com.notebook.common.PageResult;
import com.notebook.common.Result;
import com.notebook.dto.NoteDTO;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.Note;
import com.notebook.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    
    private final NoteService noteService;
    
    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }
    
    @GetMapping
    public Result<PageResult<Note>> list(NoteQueryDTO query) {
        return Result.success(noteService.list(query));
    }
    
    @GetMapping("/{id}")
    public Result<Note> get(@PathVariable Long id) {
        Note note = noteService.getById(id);
        if (note == null) {
            return Result.error(404, "笔记不存在");
        }
        return Result.success(note);
    }
    
    @PostMapping
    public Result<Note> create(@Valid @RequestBody NoteDTO dto) {
        return Result.success("创建成功", noteService.create(dto));
    }
    
    @PutMapping("/{id}")
    public Result<Note> update(@PathVariable Long id, @Valid @RequestBody NoteDTO dto) {
        return Result.success("更新成功", noteService.update(id, dto));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noteService.delete(id);
        return Result.success("删除成功", null);
    }
    
    @PostMapping("/batch/delete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        noteService.batchDelete(ids);
        return Result.success("批量删除成功", null);
    }
    
    @PutMapping("/{id}/pin")
    public Result<Note> togglePin(@PathVariable Long id) {
        return Result.success(noteService.togglePin(id));
    }
    
    @PutMapping("/{id}/favorite")
    public Result<Note> toggleFavorite(@PathVariable Long id) {
        return Result.success(noteService.toggleFavorite(id));
    }
    
    @PutMapping("/{id}/archive")
    public Result<Note> toggleArchive(@PathVariable Long id) {
        return Result.success(noteService.toggleArchive(id));
    }
    
    @PutMapping("/{id}/private")
    public Result<Note> togglePrivate(@PathVariable Long id) {
        return Result.success(noteService.togglePrivate(id));
    }
    
    @PutMapping("/{id}/category")
    public Result<Void> moveCategory(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        noteService.moveCategory(id, body.get("categoryId"));
        return Result.success("移动成功", null);
    }
    
    @PostMapping("/batch/move")
    public Result<Void> batchMove(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) body.get("ids");
        Long categoryId = ((Number) body.get("categoryId")).longValue();
        noteService.batchMoveCategory(ids, categoryId);
        return Result.success("批量移动成功", null);
    }
    
    @PostMapping("/batch/archive")
    public Result<Void> batchArchive(@RequestBody List<Long> ids) {
        noteService.batchArchive(ids);
        return Result.success("批量归档成功", null);
    }
}
