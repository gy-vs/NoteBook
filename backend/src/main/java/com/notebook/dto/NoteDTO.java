package com.notebook.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class NoteDTO {
    
    @NotBlank(message = "笔记标题不能为空")
    @Size(max = 200, message = "笔记标题不能超过200个字符")
    private String title;
    
    private String content;
    
    private Long categoryId;
    
    private List<Long> tagIds;
}
