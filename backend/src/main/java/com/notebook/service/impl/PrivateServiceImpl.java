package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.notebook.common.Result;
import com.notebook.entity.Note;
import com.notebook.entity.PrivateSetting;
import com.notebook.mapper.NoteMapper;
import com.notebook.mapper.PrivateSettingMapper;
import com.notebook.mapper.TagMapper;
import com.notebook.service.PrivateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PrivateServiceImpl implements PrivateService {

    private final PrivateSettingMapper privateSettingMapper;
    private final NoteMapper noteMapper;
    private final TagMapper tagMapper;

    public PrivateServiceImpl(PrivateSettingMapper privateSettingMapper, NoteMapper noteMapper, TagMapper tagMapper) {
        this.privateSettingMapper = privateSettingMapper;
        this.noteMapper = noteMapper;
        this.tagMapper = tagMapper;
    }

    @Override
    @Transactional
    public Result<Map<String, Object>> verifyPassword(String password) {
        PrivateSetting setting = getPrivateSetting();
        
        if (setting == null) {
            return Result.error(400, "请先设置私密日记密码");
        }

        if (setting.getIsLocked()) {
            return Result.error(403, "私密日记已被锁定，请联系管理员解锁");
        }

        String encryptedPassword = encryptPassword(password);
        
        if (encryptedPassword.equals(setting.getPassword())) {
            resetFailedAttempts();
            Map<String, Object> result = new HashMap<>();
            result.put("verified", true);
            result.put("message", "验证成功");
            return Result.success(result);
        } else {
            int failedAttempts = setting.getFailedAttempts() + 1;
            
            if (failedAttempts >= 3) {
                clearAllPrivateNotes();
                setting.setFailedAttempts(0);
                setting.setIsLocked(true);
                privateSettingMapper.updateById(setting);
                return Result.error(403, "密码错误3次，已清空所有私密日记并锁定");
            }
            
            setting.setFailedAttempts(failedAttempts);
            setting.setLastFailedAt(LocalDateTime.now());
            privateSettingMapper.updateById(setting);
            
            return Result.error(401, "密码错误，还剩 " + (3 - failedAttempts) + " 次机会");
        }
    }

    @Override
    @Transactional
    public Result<Void> setPassword(String password) {
        if (password == null || password.length() < 4) {
            return Result.error(400, "密码长度至少4位");
        }
        
        PrivateSetting setting = getPrivateSetting();
        String encryptedPassword = encryptPassword(password);
        
        if (setting == null) {
            setting = new PrivateSetting();
            setting.setPassword(encryptedPassword);
            setting.setFailedAttempts(0);
            setting.setIsLocked(false);
            privateSettingMapper.insert(setting);
        } else {
            setting.setPassword(encryptedPassword);
            setting.setFailedAttempts(0);
            setting.setIsLocked(false);
            privateSettingMapper.updateById(setting);
        }
        
        return Result.success("密码设置成功", null);
    }

    @Override
    @Transactional
    public Result<Void> resetFailedAttempts() {
        LambdaUpdateWrapper<PrivateSetting> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(PrivateSetting::getFailedAttempts, 0);
        privateSettingMapper.update(null, wrapper);
        return Result.success("重置成功", null);
    }

    @Override
    @Transactional
    public Result<Void> addToPrivate(Long noteId) {
        Note note = noteMapper.selectById(noteId);
        if (note == null || note.getIsDeleted()) {
            return Result.error(404, "笔记不存在");
        }
        if (note.getIsPrivate()) {
            return Result.error(400, "该笔记已经是私密笔记");
        }
        
        note.setIsPrivate(true);
        noteMapper.updateById(note);
        return Result.success("已添加到私密日记", null);
    }

    @Override
    @Transactional
    public Result<Void> removeFromPrivate(Long noteId) {
        Note note = noteMapper.selectById(noteId);
        if (note == null) {
            return Result.error(404, "笔记不存在");
        }
        if (!note.getIsPrivate()) {
            return Result.error(400, "该笔记不是私密笔记");
        }
        
        note.setIsPrivate(false);
        noteMapper.updateById(note);
        return Result.success("已从私密日记移出", null);
    }

    @Override
    public Result<List<Note>> getPrivateNotes() {
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Note::getIsDeleted, false)
               .eq(Note::getIsPrivate, true)
               .orderByDesc(Note::getIsPinned)
               .orderByDesc(Note::getUpdatedAt);
        
        List<Note> notes = noteMapper.selectList(wrapper);
        
        notes.forEach(note -> {
            note.setTags(tagMapper.selectByNoteId(note.getId()));
        });
        
        return Result.success(notes);
    }

    @Override
    public boolean hasPassword() {
        PrivateSetting setting = getPrivateSetting();
        return setting != null && setting.getPassword() != null;
    }

    private PrivateSetting getPrivateSetting() {
        List<PrivateSetting> settings = privateSettingMapper.selectList(null);
        return settings.isEmpty() ? null : settings.get(0);
    }

    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes());
    }

    @Transactional
    protected void clearAllPrivateNotes() {
        LambdaUpdateWrapper<Note> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Note::getIsPrivate, true)
               .eq(Note::getIsDeleted, false)
               .set(Note::getIsPrivate, false);
        noteMapper.update(null, wrapper);
    }
}
