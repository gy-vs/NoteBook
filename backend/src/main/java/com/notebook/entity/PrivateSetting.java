package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("private_setting")
public class PrivateSetting {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String password;
    
    private Integer failedAttempts;
    
    private LocalDateTime lastFailedAt;
    
    private Boolean isLocked;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
