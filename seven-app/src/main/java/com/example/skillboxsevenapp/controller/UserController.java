package com.example.skillboxsevenapp.controller;

import com.example.skillboxsevenapp.dto.user.CreateUserRequest;
import com.example.skillboxsevenapp.dto.user.UpdateUserRequest;
import com.example.skillboxsevenapp.dto.user.UserDto;
import com.example.skillboxsevenapp.model.User;
import com.example.skillboxsevenapp.model.enums.RoleType;
import com.example.skillboxsevenapp.repository.UserRepository;
import com.example.skillboxsevenapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_MANAGER')")
    public Flux<UserDto> getAllUsers(@AuthenticationPrincipal UserDetails userDetails) {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<UserDto> getUserById(@PathVariable String id,
                                     @AuthenticationPrincipal UserDetails userDetails) {
        return userService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_MANAGER')")
    public Mono<UserDto> createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_MANAGER')")
    public Mono<UserDto> updateUser(@PathVariable String id,
                                    @Valid @RequestBody UpdateUserRequest request,
                                    @AuthenticationPrincipal User currentUser) {

        boolean isManager = currentUser.getRoles().contains(RoleType.ROLE_MANAGER);

        if (!isManager && !currentUser.getId().equals(id)) {
            return Mono.error(new AccessDeniedException("You can only update your own profile"));
        }

        if (!isManager && request.getRoles() != null && !request.getRoles().isEmpty()) {
            return Mono.error(new AccessDeniedException("Only managers can change roles"));
        }

        return userService.update(id, request, currentUser);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_MANAGER')")
    public Mono<Void> deleteUser(@PathVariable String id,
                                 @AuthenticationPrincipal User currentUser) {

        if (currentUser.getId().equals(id)) {
            return Mono.error(new AccessDeniedException("You cannot delete your own account"));
        }

        return userService.delete(id);
    }
}
