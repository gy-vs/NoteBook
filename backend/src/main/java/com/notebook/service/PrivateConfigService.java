package com.notebook.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.notebook.entity.PrivateConfig;
import com.notebook.mapper.PrivateConfigMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrivateConfigService {
    
    private final PrivateConfigMapper privateConfigMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public PrivateConfigService(PrivateConfigMapper privateConfigMapper) {
        this.privateConfigMapper = privateConfigMapper;
    }
    
    public PrivateConfig getConfig() {
        return privateConfigMapper.selectById(1);
    }
    
    @Transactional
    public boolean verifyPassword(String password) {
        PrivateConfig config = getConfig();
        if (config.getIsLocked() == 1) {
            return false;
        }
        
        boolean matches = passwordEncoder.matches(password, config.getPassword());
        if (matches) {
            resetFailedAttempts();
        } else {
            incrementFailedAttempts();
        }
        return matches;
    }
    
    @Transactional
    public void incrementFailedAttempts() {
        LambdaUpdateWrapper<PrivateConfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PrivateConfig::getId, 1)
               .setSql("failed_attempts = failed_attempts + 1");
        privateConfigMapper.update(null, wrapper);
    }
    
    @Transactional
    public void resetFailedAttempts() {
        LambdaUpdateWrapper<PrivateConfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PrivateConfig::getId, 1)
               .set(PrivateConfig::getFailedAttempts, 0);
        privateConfigMapper.update(null, wrapper);
    }
    
    public int getFailedAttempts() {
        PrivateConfig config = getConfig();
        return config.getFailedAttempts();
    }
    
    @Transactional
    public void lockConfig() {
        LambdaUpdateWrapper<PrivateConfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PrivateConfig::getId, 1)
               .set(PrivateConfig::getIsLocked, 1);
        privateConfigMapper.update(null, wrapper);
    }
    
    @Transactional
    public void unlockConfig(String newPassword) {
        LambdaUpdateWrapper<PrivateConfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PrivateConfig::getId, 1)
               .set(PrivateConfig::getIsLocked, 0)
               .set(PrivateConfig::getFailedAttempts, 0)
               .set(PrivateConfig::getPassword, passwordEncoder.encode(newPassword));
        privateConfigMapper.update(null, wrapper);
    }
    
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        PrivateConfig config = getConfig();
        if (!passwordEncoder.matches(oldPassword, config.getPassword())) {
            throw new IllegalArgumentException("原密码错误");
        }
        
        LambdaUpdateWrapper<PrivateConfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PrivateConfig::getId, 1)
               .set(PrivateConfig::getPassword, passwordEncoder.encode(newPassword));
        privateConfigMapper.update(null, wrapper);
    }
}
