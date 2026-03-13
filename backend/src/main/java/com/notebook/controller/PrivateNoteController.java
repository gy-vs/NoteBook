package com.notebook.controller;

import com.notebook.common.PageResult;
import com.notebook.common.Result;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.Note;
import com.notebook.service.NoteService;
import com.notebook.service.PrivateConfigService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/private")
public class PrivateNoteController {
    
    private final NoteService noteService;
    private final PrivateConfigService privateConfigService;
    
    public PrivateNoteController(NoteService noteService, PrivateConfigService privateConfigService) {
        this.noteService = noteService;
        this.privateConfigService = privateConfigService;
    }
    
    @PostMapping("/verify")
    public Result<Map<String, Object>> verifyPassword(@RequestBody Map<String, String> body) {
        String password = body.get("password");
        if (password == null || password.isEmpty()) {
            return Result.error(400, "密码不能为空");
        }
        
        boolean verified = privateConfigService.verifyPassword(password);
        int failedAttempts = privateConfigService.getFailedAttempts();
        
        if (verified) {
            return Result.success("验证成功", Map.of("verified", true, "failedAttempts", failedAttempts));
        } else {
            if (failedAttempts >= 3) {
                privateConfigService.lockConfig();
                noteService.clearAllPrivate();
                return Result.error(403, "密码错误3次，私密日记已被保护，所有私密笔记已解除私密状态");
            }
            return Result.error(401, "密码错误，还剩 " + (3 - failedAttempts) + " 次机会");
        }
    }
    
    @GetMapping("/notes")
    public Result<PageResult<Note>> listPrivate(NoteQueryDTO query) {
        return Result.success(noteService.listPrivate(query));
    }
    
    @PutMapping("/notes/{id}/private")
    public Result<Note> togglePrivate(@PathVariable Long id) {
        return Result.success(noteService.togglePrivate(id));
    }
    
    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        return Result.success(Map.of(
            "failedAttempts", privateConfigService.getFailedAttempts(),
            "isLocked", privateConfigService.getConfig().getIsLocked()
        ));
    }
    
    @PostMapping("/unlock")
    public Result<Void> unlock(@RequestBody Map<String, String> body) {
        String newPassword = body.get("newPassword");
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error(400, "新密码至少6位");
        }
        privateConfigService.unlockConfig(newPassword);
        return Result.success("解锁成功", null);
    }
}
