package com.example.springbootnewsportal.service.impl;

import com.example.springbootnewsportal.dto.service.UserDto;
import com.example.springbootnewsportal.entity.User;
import com.example.springbootnewsportal.exception.ForbiddenException;
import com.example.springbootnewsportal.mapper.UserMapper;
import com.example.springbootnewsportal.repository.UserRepository;
import com.example.springbootnewsportal.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto update(Long id, UserDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            User currentUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new EntityNotFoundException("Current user not found"));

            boolean isSameUser = user.getId().equals(currentUser.getId());
            boolean isAdmin = currentUser.getRoles().contains("ROLE_ADMIN");
            boolean isModerator = currentUser.getRoles().contains("ROLE_MODERATOR");
            boolean hasOnlyUserRole = currentUser.getRoles().size() == 1 &&
                    currentUser.getRoles().contains("ROLE_USER");

            if (hasOnlyUserRole && !isSameUser) {
                throw new ForbiddenException("You can only update your own profile");
            }

            if (!isSameUser && !isAdmin && !isModerator) {
                throw new ForbiddenException("You don't have permission to update other users");
            }
        }

        if (!user.getUsername().equals(dto.getUsername()) &&
                userRepository.existsByUsername(dto.getUsername())) {
            throw new ValidationException("Username already exists");
        }

        if (!user.getEmail().equals(dto.getEmail()) &&
                userRepository.existsByEmail(dto.getEmail())) {
            throw new ValidationException("Email already exists");
        }

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        return UserMapper.entityToDto(updatedUser);
    }

    @Override
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            User currentUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new EntityNotFoundException("Current user not found"));

            boolean isSameUser = user.getId().equals(currentUser.getId());
            boolean isAdmin = currentUser.getRoles().contains("ROLE_ADMIN");
            boolean isModerator = currentUser.getRoles().contains("ROLE_MODERATOR");
            boolean hasOnlyUserRole = currentUser.getRoles().size() == 1 &&
                    currentUser.getRoles().contains("ROLE_USER");

            if (hasOnlyUserRole && !isSameUser) {
                throw new ForbiddenException("You cannot delete other users' profiles");
            }

            if (!isSameUser && !isAdmin && !isModerator) {
                throw new ForbiddenException("You don't have permission to delete other users");
            }
        }

        userRepository.delete(user);
    }

    @Override
    public UserDto create(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ValidationException("Username already exists");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ValidationException("Email already exists");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(dto.getRoles() != null ? dto.getRoles() : Set.of("ROLE_USER"));

        User createdUser = userRepository.save(user);
        return UserMapper.entityToDto(createdUser);
    }

    @Override
    public UserDto findById(Long id) {
        return UserMapper.entityToDto(userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id)));
    }

    @Override
    public UserDto findByUsername(String username) {
        return UserMapper.entityToDto(userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found")));
    }

    @Override
    public Page<UserDto> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserMapper::entityToDto);
    }
}
