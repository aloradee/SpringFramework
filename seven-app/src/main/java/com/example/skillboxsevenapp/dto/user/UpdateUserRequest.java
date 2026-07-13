package com.example.skillboxsevenapp.dto.user;

import com.example.skillboxsevenapp.model.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRequest {
    private String username;
    private String email;
    private String password;
    private Set<RoleType> roles = new HashSet<>();
}
