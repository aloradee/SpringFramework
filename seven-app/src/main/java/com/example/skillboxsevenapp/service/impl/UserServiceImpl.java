package com.example.skillboxsevenapp.service.impl;

import com.example.skillboxsevenapp.dto.user.CreateUserRequest;
import com.example.skillboxsevenapp.dto.user.UpdateUserRequest;
import com.example.skillboxsevenapp.dto.user.UserDto;
import com.example.skillboxsevenapp.mapper.UserMapper;
import com.example.skillboxsevenapp.model.User;
import com.example.skillboxsevenapp.model.enums.RoleType;
import com.example.skillboxsevenapp.repository.UserRepository;
import com.example.skillboxsevenapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Flux<UserDto> findAll() {
        return userRepository.findAll()
                .map(userMapper::toDTO);
    }

    @Override
    public Mono<UserDto> findById(String id) {
        return userRepository.findById(id)
                .map(userMapper::toDTO);
    }

    @Override
    public Mono<UserDto> create(CreateUserRequest request) {
        return userRepository.findByUsername(request.getUsername())
                .flatMap(existing -> Mono.error(new RuntimeException("User already exists")))
                .switchIfEmpty(Mono.defer(() -> {
                    User user = new User();
                    user.setUsername(request.getUsername());
                    user.setEmail(request.getEmail());
                    user.setPassword(passwordEncoder.encode(request.getPassword()));

                    Set<RoleType> roles = new HashSet<>();
                    roles.add(RoleType.ROLE_USER);
                    user.setRoles(roles);

                    return userRepository.save(user)
                            .map(userMapper::toDTO);
                }))
                .cast(UserDto.class);
    }

    @Override
    public Mono<UserDto> update(String id, UpdateUserRequest request, User currentUser) {
        return userRepository.findById(id)
                .flatMap(existingUser -> {
                    if (request.getUsername() != null && !request.getUsername().isBlank()) {
                        existingUser.setUsername(request.getUsername());
                    }
                    if (request.getEmail() != null && !request.getEmail().isBlank()) {
                        existingUser.setEmail(request.getEmail());
                    }
                    if (request.getPassword() != null && !request.getPassword().isBlank()) {
                        existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
                    }

                    boolean isManager = currentUser.getRoles().contains(RoleType.ROLE_MANAGER);
                    if (isManager && request.getRoles() != null && !request.getRoles().isEmpty()) {
                        existingUser.setRoles(request.getRoles());
                    }

                    return userRepository.save(existingUser);
                })
                .map(userMapper::toDTO);
    }

    @Override
    public Mono<Void> delete(String id) {
        return userRepository.deleteById(id);
    }
}
