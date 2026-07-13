package com.example.skillboxsevenapp.service.impl;

import com.example.skillboxsevenapp.dto.task.CreateTaskRequest;
import com.example.skillboxsevenapp.dto.task.TaskDto;
import com.example.skillboxsevenapp.dto.task.UpdateTaskRequest;
import com.example.skillboxsevenapp.mapper.TaskMapper;
import com.example.skillboxsevenapp.model.Task;
import com.example.skillboxsevenapp.model.User;
import com.example.skillboxsevenapp.repository.TaskRepository;
import com.example.skillboxsevenapp.repository.UserRepository;
import com.example.skillboxsevenapp.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashSet;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    @Override
    public Flux<TaskDto> findAll() {
        return taskRepository.findAll()
                .flatMap(this::enrichTaskWithUsers);
    }

    @Override
    public Mono<TaskDto> findById(String id) {
        return taskRepository.findById(id)
                .flatMap(this::enrichTaskWithUsers)
                .switchIfEmpty(Mono.error(new RuntimeException("Task not found with id: " + id)));
    }

    @Override
    public Mono<TaskDto> create(CreateTaskRequest request) {
        Task task = new Task();
        task.setName(request.getName());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setAuthorId(request.getAuthorId());
        task.setAssigneeId(request.getAssigneeId());
        task.setObserverIds(new HashSet<>());
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());

        return taskRepository.save(task)
                .flatMap(this::enrichTaskWithUsers);
    }

    @Override
    public Mono<TaskDto> update(String id, UpdateTaskRequest request) {
        return taskRepository.findById(id)
                .flatMap(existingTask -> {
                    if (request.getName() != null && !request.getName().isBlank()) {
                        existingTask.setName(request.getName());
                    }
                    if (request.getDescription() != null) {
                        existingTask.setDescription(request.getDescription());
                    }
                    if (request.getStatus() != null) {
                        existingTask.setStatus(request.getStatus());
                    }
                    if (request.getAssigneeId() != null && !request.getAssigneeId().isBlank()) {
                        existingTask.setAssigneeId(request.getAssigneeId());
                    }
                    existingTask.setUpdatedAt(Instant.now());
                    return taskRepository.save(existingTask);
                })
                .flatMap(this::enrichTaskWithUsers)
                .switchIfEmpty(Mono.error(new RuntimeException("Task not found with id: " + id)));
    }

    @Override
    public Mono<TaskDto> addObserver(String taskId, String userId) {
        return taskRepository.findById(taskId)
                .flatMap(task -> userRepository.findById(userId)
                        .flatMap(user -> {
                            task.getObserverIds().add(userId);
                            task.setUpdatedAt(Instant.now());
                            return taskRepository.save(task);
                        })
                        .switchIfEmpty(Mono.error(new RuntimeException("User not found with id: " + userId)))
                )
                .flatMap(this::enrichTaskWithUsers)
                .switchIfEmpty(Mono.error(new RuntimeException("Task not found with id: " + taskId)));
    }

    @Override
    public Mono<Void> delete(String id) {
        return taskRepository.findById(id)
                .flatMap(task -> taskRepository.deleteById(id))
                .switchIfEmpty(Mono.error(new RuntimeException("Task not found with id: " + id)));
    }

    private Mono<TaskDto> enrichTaskWithUsers(Task task) {
        Mono<User> authorMono = task.getAuthorId() != null ?
                userRepository.findById(task.getAuthorId()).defaultIfEmpty(new User()) :
                Mono.just(new User());

        Mono<User> assigneeMono = task.getAssigneeId() != null ?
                userRepository.findById(task.getAssigneeId()).defaultIfEmpty(new User()) :
                Mono.just(new User());

        Flux<User> observersFlux = task.getObserverIds() != null && !task.getObserverIds().isEmpty() ?
                userRepository.findByIdIn(task.getObserverIds()) :
                Flux.empty();

        return Mono.zip(
                authorMono,
                assigneeMono,
                observersFlux.collectList()
        ).map(tuple -> {
            task.setAuthor(tuple.getT1());
            task.setAssignee(tuple.getT2());
            task.setObservers(new HashSet<>(tuple.getT3()));

            return taskMapper.toDTO(task);
        });
    }
}
