package com.example.skillboxsevenapp.mapper;

import com.example.skillboxsevenapp.model.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface TaskMapper {

    @Mapping(target = "author", source = "author")
    @Mapping(target = "assignee", source = "assignee")
    @Mapping(target = "observers", source = "observers")
    com.example.skillboxsevenapp.dto.task.TaskDto toDTO(Task task);
}
