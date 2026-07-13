package com.example.skillboxsevenapp.web.controller;

import com.example.skillboxsevenapp.AbstractTest;
import com.example.skillboxsevenapp.dto.user.CreateUserRequest;
import com.example.skillboxsevenapp.dto.user.UserDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

public class UserControllerTest extends AbstractTest {

    @Test
    public void whenGetAllUsers_thenReturnListOfUsersFromDatabase() {
        webTestClient.get().uri("/api/users")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(UserDto.class)
                .hasSize(3);
    }

    @Test
    public void whenGetUserById_thenReturnUserById() {
        webTestClient.get().uri("/api/users/{id}", FIRST_USER_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserDto.class)
                .value(userDto -> {
                    assertEquals(FIRST_USER_ID, userDto.getId());
                    assertEquals("John Doe", userDto.getUsername());
                    assertEquals("john@example.com", userDto.getEmail());
                });
    }

    @Test
    public void whenGetUserByInvalidId_thenReturnNotFound() {
        webTestClient.get().uri("/api/users/{id}", "invalid-id")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    public void whenCreateUser_thenReturnNewUserWithId() {
        StepVerifier.create(userRepository.count())
                .expectNext(3L)
                .expectComplete()
                .verify();

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("New User");
        request.setEmail("newuser@example.com");

        webTestClient.post()
                .uri("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CreateUserRequest.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(UserDto.class)
                .value(response -> {
                    assertNotNull(response.getId());
                    assertEquals("New User", response.getUsername());
                    assertEquals("newuser@example.com", response.getEmail());
                });

        StepVerifier.create(userRepository.count())
                .expectNext(4L)
                .expectComplete()
                .verify();
    }

    @Test
    public void whenUpdateUser_thenReturnUpdatedUser() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("Updated Name");
        request.setEmail("updated@example.com");

        webTestClient.put()
                .uri("/api/users/{id}", FIRST_USER_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CreateUserRequest.class)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserDto.class)
                .value(response -> {
                    assertEquals("Updated Name", response.getUsername());
                    assertEquals("updated@example.com", response.getEmail());
                });

        StepVerifier.create(userRepository.findByUsername("John Doe"))
                .expectNextCount(0L)
                .verifyComplete();

        StepVerifier.create(userRepository.findByUsername("Updated Name"))
                .expectNextCount(1L)
                .verifyComplete();
    }

    @Test
    public void whenDeleteUserById_thenRemoveUserFromDatabase() {
        webTestClient.delete()
                .uri("/api/users/{id}", FIRST_USER_ID)
                .exchange()
                .expectStatus().isNoContent();

        StepVerifier.create(userRepository.count())
                .expectNext(2L)
                .expectComplete()
                .verify();
    }

    @Test
    public void whenCreateUserWithInvalidEmail_thenReturnBadRequest() {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("Test User");
        request.setEmail("invalid-email");

        webTestClient.post()
                .uri("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CreateUserRequest.class)
                .exchange()
                .expectStatus().isBadRequest();
    }
}