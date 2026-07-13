package com.example.springbootnewsportal.dto.service;

import com.example.springbootnewsportal.entity.Comment;
import com.example.springbootnewsportal.entity.News;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private String password;
    private Set<String> roles;
    private LocalDateTime createdAt;
    private List<News> news;
    private List<Comment> comments;
}
