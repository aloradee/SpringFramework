package com.example.skillboxsevenapp.controller;

import com.example.skillboxsevenapp.dto.task.CreateTaskRequest;
import com.example.skillboxsevenapp.dto.task.TaskDto;
import com.example.skillboxsevenapp.dto.task.UpdateTaskRequest;
import com.example.skillboxsevenapp.model.User;
import com.example.skillboxsevenapp.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_MANAGER')")
    public Flux<TaskDto> getAllTasks(@AuthenticationPrincipal User user) {
        return taskService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<TaskDto> getTaskById(@PathVariable String id,
                                     @AuthenticationPrincipal User user) {
        return taskService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_MANAGER')")
    public Mono<TaskDto> createTask(@Valid @RequestBody CreateTaskRequest request,
                                    @AuthenticationPrincipal User user) {
        request.setAuthorId(user.getId());
        return taskService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_MANAGER')")
    public Mono<TaskDto> updateTask(@PathVariable String id,
                                    @Valid @RequestBody UpdateTaskRequest request,
                                    @AuthenticationPrincipal User user) {
        return taskService.update(id, request);
    }

    @PostMapping("/{taskId}/observers/{userId}")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<TaskDto> addObserver(@PathVariable String taskId,
                                     @PathVariable String userId,
                                     @AuthenticationPrincipal User user) {
        return taskService.addObserver(taskId, userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_MANAGER')")
    public Mono<Void> deleteTask(@PathVariable String id,
                                 @AuthenticationPrincipal User user) {
        return taskService.delete(id);
    }
}
