package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.request.CommentRequest;
import com.example.springbootnewsportal.dto.response.CommentResponse;
import com.example.springbootnewsportal.dto.service.CommentDto;
import com.example.springbootnewsportal.entity.Comment;

public class CommentMapper {
    public static CommentDto requestToDto(CommentRequest request) {
        return request == null ? null : CommentDto.builder()
                .content(request.getContent())
                .build();
    }

    public static CommentResponse toResponse(CommentDto dto) {
        return dto == null ? null : CommentResponse.builder()
                .id(dto.getId())
                .content(dto.getContent())
                .newsId(dto.getNews().getId())
                .authorId(dto.getAuthor().getId())
                .authorUsername(dto.getAuthor().getUsername())
                .createdAt(dto.getCreatedAt())
                .build();
    }

    public static Comment toEntity(CommentDto dto) {
        return dto == null ? null : Comment.builder()
                .id(dto.getId())
                .news(dto.getNews())
                .author(dto.getAuthor())
                .content(dto.getContent())
                .createdAt(dto.getCreatedAt())
                .build();
    }

    public static CommentDto entityToDto(Comment comment) {
        return comment == null ? null : CommentDto.builder()
                .id(comment.getId())
                .author(comment.getAuthor())
                .news(comment.getNews())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
