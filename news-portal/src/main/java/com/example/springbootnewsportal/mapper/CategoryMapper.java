package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.request.CategoryRequest;
import com.example.springbootnewsportal.dto.response.CategoryResponse;
import com.example.springbootnewsportal.dto.service.CategoryDto;
import com.example.springbootnewsportal.entity.Category;

public class CategoryMapper {
    public static CategoryDto requestToDto(CategoryRequest request) {
        return request == null ? null : CategoryDto.builder()
                .name(request.getName())
                .build();
    }

    public static CategoryResponse toResponse(CategoryDto categoryDto) {
        return categoryDto == null ? null : CategoryResponse.builder()
                .id(categoryDto.getId())
                .name(categoryDto.getName())
                .newsCount(categoryDto.getNews() != null ? categoryDto.getNews().size() : 0)
                .createdAt(categoryDto.getCreatedAt())
                .build();
    }

    public static Category toEntity(CategoryDto dto) {
        return dto == null ? null : Category.builder()
                .id(dto.getId())
                .name(dto.getName())
                .news(dto.getNews())
                .build();
    }

    public static CategoryDto entityToDto(Category category) {
        return category == null ? null : CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .createdAt(category.getCreatedAt())
                .news(category.getNews())
                .build();
    }
}
