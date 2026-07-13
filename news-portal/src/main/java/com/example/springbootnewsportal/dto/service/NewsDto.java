package com.example.springbootnewsportal.dto.service;

import com.example.springbootnewsportal.entity.Category;
import com.example.springbootnewsportal.entity.Comment;
import com.example.springbootnewsportal.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NewsDto {
    private Long id;
    private String title;
    private String content;
    private User author;
    private Category category;
    private Long categoryId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Comment> comments;
}
