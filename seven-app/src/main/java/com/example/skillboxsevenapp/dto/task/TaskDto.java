package com.example.skillboxsevenapp.dto.task;

import com.example.skillboxsevenapp.dto.user.UserDto;
import com.example.skillboxsevenapp.model.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskDto {
    private String id;
    private String name;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;
    private TaskStatus status;
    private String authorId;
    private String assigneeId;
    private Set<String> observerIds = new HashSet<>();
    private UserDto author;
    private UserDto assignee;
    private Set<UserDto> observers = new HashSet<>();
}
