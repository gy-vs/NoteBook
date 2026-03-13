package com.notebook.dto;

import lombok.Data;

@Data
public class NoteQueryDTO {
    private Integer page = 1;
    private Integer size = 20;
    private Long categoryId;
    private Long tagId;
    private String keyword;
    private Boolean isPinned;
    private Boolean isFavorited;
    private Boolean isArchived;
    private String sortBy = "updatedAt";
    private String sortOrder = "desc";
}
