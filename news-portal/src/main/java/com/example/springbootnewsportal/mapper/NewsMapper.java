package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.request.NewsRequest;
import com.example.springbootnewsportal.dto.response.NewsResponse;
import com.example.springbootnewsportal.dto.response.NewsWithCommentsResponse;
import com.example.springbootnewsportal.dto.service.NewsDto;
import com.example.springbootnewsportal.entity.News;

public class NewsMapper {
    public static NewsResponse toResponse(NewsDto dto) {
        return dto == null ? null : NewsResponse.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .content(dto.getContent())
                .authorId(dto.getAuthor().getId())
                .authorUsername(dto.getAuthor().getUsername())
                .categoryId(dto.getCategory().getId())
                .categoryName(dto.getCategory().getName())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .commentCount(dto.getComments().size())
                .build();
    }

    public static NewsWithCommentsResponse toResponseWithComments(NewsDto dto) {
        return dto == null ? null : NewsWithCommentsResponse.builder()
                .comments(dto.getComments()
                        .stream()
                        .map(CommentMapper::entityToDto)
                        .map(CommentMapper::toResponse).toList())
                .build();
    }

    public static NewsDto requestToDto(NewsRequest request) {
        return request == null ? null : NewsDto.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .categoryId(request.getCategoryId())
                .build();
    }

    public static NewsDto entityToDto(News news) {
        return news == null ? null : NewsDto.builder()
                .id(news.getId())
                .title(news.getTitle())
                .content(news.getContent())
                .author(news.getAuthor())
                .category(news.getCategory())
                .createdAt(news.getCreatedAt())
                .updatedAt(news.getUpdatedAt())
                .comments(news.getComments())
                .build();
    }

    public static News toEntity(NewsDto dto) {
        return dto == null ? null : News.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .content(dto.getContent())
                .author(dto.getAuthor())
                .category(dto.getCategory())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .comments(dto.getComments())
                .build();
    }
}
