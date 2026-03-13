package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.entity.Note;
import com.notebook.service.TrashService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trash")
public class TrashController {
    
    private final TrashService trashService;
    
    public TrashController(TrashService trashService) {
        this.trashService = trashService;
    }
    
    @GetMapping
    public Result<List<Note>> list() {
        return Result.success(trashService.list());
    }
    
    @PutMapping("/{id}/restore")
    public Result<Note> restore(@PathVariable Long id) {
        return Result.success("恢复成功", trashService.restore(id));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> permanentDelete(@PathVariable Long id) {
        trashService.permanentDelete(id);
        return Result.success("彻底删除成功", null);
    }
    
    @DeleteMapping
    public Result<Void> clear() {
        trashService.clear();
        return Result.success("清空回收站成功", null);
    }
}
