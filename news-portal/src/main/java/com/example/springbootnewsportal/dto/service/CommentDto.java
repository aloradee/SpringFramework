package com.example.springbootnewsportal.dto.service;

import com.example.springbootnewsportal.entity.News;
import com.example.springbootnewsportal.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentDto {
    private Long id;
    private String content;
    private News news;
    private User author;
    private LocalDateTime createdAt;
}
