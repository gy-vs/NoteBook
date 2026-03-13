package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.entity.Note;
import com.notebook.service.PrivateService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/private")
public class PrivateController {

    private final PrivateService privateService;

    public PrivateController(PrivateService privateService) {
        this.privateService = privateService;
    }

    @PostMapping("/verify")
    public Result<Map<String, Object>> verifyPassword(@RequestBody Map<String, String> body) {
        String password = body.get("password");
        if (password == null) {
            return Result.error(400, "密码不能为空");
        }
        return privateService.verifyPassword(password);
    }

    @PostMapping("/password")
    public Result<Void> setPassword(@RequestBody Map<String, String> body) {
        String password = body.get("password");
        if (password == null) {
            return Result.error(400, "密码不能为空");
        }
        return privateService.setPassword(password);
    }

    @GetMapping("/has-password")
    public Result<Boolean> hasPassword() {
        return Result.success(privateService.hasPassword());
    }

    @PutMapping("/reset-attempts")
    public Result<Void> resetAttempts() {
        return privateService.resetFailedAttempts();
    }

    @PutMapping("/notes/{id}/add")
    public Result<Void> addToPrivate(@PathVariable Long id) {
        return privateService.addToPrivate(id);
    }

    @PutMapping("/notes/{id}/remove")
    public Result<Void> removeFromPrivate(@PathVariable Long id) {
        return privateService.removeFromPrivate(id);
    }

    @GetMapping("/notes")
    public Result<List<Note>> getPrivateNotes() {
        return privateService.getPrivateNotes();
    }
}
