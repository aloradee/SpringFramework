package com.example.skillboxsevenapp.service;

import com.example.skillboxsevenapp.dto.task.TaskDto;
import com.example.skillboxsevenapp.dto.task.CreateTaskRequest;
import com.example.skillboxsevenapp.dto.task.UpdateTaskRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TaskService {
    Flux<TaskDto> findAll();
    Mono<TaskDto> findById(String id);
    Mono<TaskDto> create(CreateTaskRequest request);
    Mono<TaskDto> update(String id, UpdateTaskRequest request);
    Mono<TaskDto> addObserver(String taskId, String userId);
    Mono<Void> delete(String id);
}
