package com.example.springbootnewsportal.service;

import com.example.springbootnewsportal.dto.service.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserDto create(UserDto dto);
    UserDto findById(Long id);
    UserDto findByUsername(String username);
    Page<UserDto> findAll(Pageable pageable);
    UserDto update(Long id, UserDto dto);
    void delete(Long id);
}
