package com.example.skillboxsevenapp.dto.task;

import com.example.skillboxsevenapp.model.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTaskRequest {
    private String name;
    private String description;
    private TaskStatus status;
    private String assigneeId;
}
