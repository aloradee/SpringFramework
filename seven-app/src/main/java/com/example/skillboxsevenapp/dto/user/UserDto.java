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
public class UserDto {
    private String id;
    private String username;
    private String password;
    private String email;
    private Set<RoleType> roles = new HashSet<>();
}
