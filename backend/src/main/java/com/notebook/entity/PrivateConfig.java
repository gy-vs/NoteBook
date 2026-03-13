package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("private_config")
public class PrivateConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String password;
    
    private Integer failedAttempts;
    
    private Integer isLocked;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
