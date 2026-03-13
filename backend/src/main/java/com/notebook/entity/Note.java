package com.notebook.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("note")
public class Note {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String content;
    
    private Long categoryId;
    
    private Boolean isPinned;
    
    private Boolean isFavorited;
    
    private Boolean isArchived;
    
    private Boolean isDeleted;
    
    private Boolean isPrivate;
    
    private LocalDateTime deletedAt;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private Category category;
    
    @TableField(exist = false)
    private List<Tag> tags;
}
