package com.example.springbootnewsportal.mapper;

import com.example.springbootnewsportal.dto.request.UserRequest;
import com.example.springbootnewsportal.dto.response.UserResponse;
import com.example.springbootnewsportal.dto.service.UserDto;
import com.example.springbootnewsportal.entity.User;

public class UserMapper {
    public static UserDto requestToDto(UserRequest request) {
        return request == null ? null : UserDto.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();
    }

    public static UserResponse toResponse(UserDto dto) {
        return dto == null ? null : UserResponse.builder()
                .id(dto.getId())
                .username(dto.getUsername())
                .email(dto.getEmail())
                .createdAt(dto.getCreatedAt())
                .build();
    }

    public static UserDto entityToDto(User user) {
        return user == null ? null : UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .news(user.getNews())
                .comments(user.getComments())
                .build();
    }

    public static User toEntity(UserDto dto) {
        return dto == null ? null : User.builder()
                .id(dto.getId())
                .username(dto.getUsername())
                .password(dto.getPassword())
                .email(dto.getEmail())
                .createdAt(dto.getCreatedAt())
                .news(dto.getNews())
                .comments(dto.getComments())
                .build();
    }
}
