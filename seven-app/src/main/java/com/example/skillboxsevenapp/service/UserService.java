package com.example.skillboxsevenapp.service;

import com.example.skillboxsevenapp.dto.user.CreateUserRequest;
import com.example.skillboxsevenapp.dto.user.UpdateUserRequest;
import com.example.skillboxsevenapp.dto.user.UserDto;
import com.example.skillboxsevenapp.model.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserService {
    Flux<UserDto> findAll();
    Mono<UserDto> findById(String id);
    Mono<UserDto> create(CreateUserRequest request);
    Mono<UserDto> update(String id, UpdateUserRequest request, User currentUser);
    Mono<Void> delete(String id);
}
