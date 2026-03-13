package com.notebook.service;

import com.notebook.common.Result;
import com.notebook.entity.Note;

import java.util.List;
import java.util.Map;

public interface PrivateService {
    
    Result<Map<String, Object>> verifyPassword(String password);
    
    Result<Void> setPassword(String password);
    
    Result<Void> resetFailedAttempts();
    
    Result<Void> addToPrivate(Long noteId);
    
    Result<Void> removeFromPrivate(Long noteId);
    
    Result<List<Note>> getPrivateNotes();
    
    boolean hasPassword();
}
