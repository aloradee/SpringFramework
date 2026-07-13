package com.example.skillboxsevenapp.mapper;

import com.example.skillboxsevenapp.dto.user.CreateUserRequest;
import com.example.skillboxsevenapp.dto.user.UserDto;
import com.example.skillboxsevenapp.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDTO(User user);

    @Mapping(target = "id", ignore = true)
    User toEntity(CreateUserRequest request);
}
