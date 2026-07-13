package com.example.skillboxsevenapp.web.controller;

import com.example.skillboxsevenapp.AbstractTest;
import com.example.skillboxsevenapp.dto.task.CreateTaskRequest;
import com.example.skillboxsevenapp.dto.task.TaskDto;
import com.example.skillboxsevenapp.dto.task.UpdateTaskRequest;
import com.example.skillboxsevenapp.model.enums.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

public class TaskControllerTest extends AbstractTest {

    @Test
    public void whenGetAllTasks_thenReturnListOfTasksFromDatabase() {
        webTestClient.get().uri("/api/tasks")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(TaskDto.class)
                .hasSize(2);
    }

    @Test
    public void whenGetTaskById_thenReturnTaskById() {
        webTestClient.get().uri("/api/tasks/{id}", FIRST_TASK_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody(TaskDto.class)
                .value(taskDto -> {
                    assertEquals(FIRST_TASK_ID, taskDto.getId());
                    assertEquals("First Task", taskDto.getName());
                    assertEquals(TaskStatus.TODO, taskDto.getStatus());
                    assertEquals(FIRST_USER_ID, taskDto.getAuthorId());
                    assertEquals(SECOND_USER_ID, taskDto.getAssigneeId());
                });
    }

    @Test
    public void whenGetTaskByInvalidId_thenReturnNotFound() {
        webTestClient.get().uri("/api/tasks/{id}", "invalid-id")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    public void whenCreateTask_thenReturnNewTaskWithId() {
        StepVerifier.create(taskRepository.count())
                .expectNext(2L)
                .expectComplete()
                .verify();

        CreateTaskRequest request = new CreateTaskRequest();
        request.setName("Test Task");
        request.setDescription("Test Description");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setAuthorId(FIRST_USER_ID);
        request.setAssigneeId(SECOND_USER_ID);

        webTestClient.post()
                .uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CreateTaskRequest.class)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TaskDto.class)
                .value(response -> {
                    assertNotNull(response.getId());
                    assertEquals("Test Task", response.getName());
                    assertEquals("Test Description", response.getDescription());
                    assertEquals(TaskStatus.IN_PROGRESS, response.getStatus());
                    assertEquals(FIRST_USER_ID, response.getAuthorId());
                    assertEquals(SECOND_USER_ID, response.getAssigneeId());
                    assertNotNull(response.getAuthor());
                    assertNotNull(response.getAssignee());
                });

        StepVerifier.create(taskRepository.count())
                .expectNext(3L)
                .expectComplete()
                .verify();
    }

    @Test
    public void whenUpdateTask_thenReturnUpdatedTask() {
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setName("Updated Task Name");
        request.setDescription("Updated Description");
        request.setStatus(TaskStatus.DONE);
        request.setAssigneeId(THIRD_USER_ID);

        webTestClient.put()
                .uri("/api/tasks/{id}", FIRST_TASK_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), UpdateTaskRequest.class)
                .exchange()
                .expectStatus().isOk()
                .expectBody(TaskDto.class)
                .value(response -> {
                    assertEquals("Updated Task Name", response.getName());
                    assertEquals("Updated Description", response.getDescription());
                    assertEquals(TaskStatus.DONE, response.getStatus());
                    assertEquals(THIRD_USER_ID, response.getAssigneeId());
                    assertEquals(FIRST_USER_ID, response.getAuthorId());
                });
    }

    @Test
    public void whenAddObserver_thenReturnTaskWithNewObserver() {
        webTestClient.post()
                .uri("/api/tasks/{taskId}/observers/{userId}", FIRST_TASK_ID, THIRD_USER_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody(TaskDto.class)
                .value(response -> {
                    assertTrue(response.getObserverIds().contains(THIRD_USER_ID));
                    assertEquals(1, response.getObservers().size());
                    assertTrue(response.getObservers().stream()
                            .anyMatch(user -> THIRD_USER_ID.equals(user.getId())));
                });

        StepVerifier.create(taskRepository.findById(FIRST_TASK_ID))
                .assertNext(task -> {
                    assertTrue(task.getObserverIds().contains(THIRD_USER_ID));
                })
                .verifyComplete();
    }

    @Test
    public void whenAddObserverWithInvalidTaskId_thenReturnNotFound() {
        webTestClient.post()
                .uri("/api/tasks/{taskId}/observers/{userId}", "invalid-task-id", THIRD_USER_ID)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    public void whenAddObserverWithInvalidUserId_thenReturnNotFound() {
        webTestClient.post()
                .uri("/api/tasks/{taskId}/observers/{userId}", FIRST_TASK_ID, "invalid-user-id")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    public void whenDeleteTaskById_thenRemoveTaskFromDatabase() {
        webTestClient.delete()
                .uri("/api/tasks/{id}", FIRST_TASK_ID)
                .exchange()
                .expectStatus().isNoContent();

        StepVerifier.create(taskRepository.count())
                .expectNext(1L)
                .expectComplete()
                .verify();
    }

    @Test
    public void whenCreateTaskWithNonExistentAuthor_thenReturnNotFound() {
        CreateTaskRequest request = new CreateTaskRequest();
        request.setName("Test Task");
        request.setDescription("Test Description");
        request.setStatus(TaskStatus.TODO);
        request.setAuthorId("non-existent-user");
        request.setAssigneeId(SECOND_USER_ID);

        webTestClient.post()
                .uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CreateTaskRequest.class)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    public void whenUpdateTaskAssigneeToNonExistentUser_thenReturnNotFound() {
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setName("Updated Task");
        request.setDescription("Updated Description");
        request.setStatus(TaskStatus.DONE);
        request.setAssigneeId("non-existent-user");

        webTestClient.put()
                .uri("/api/tasks/{id}", FIRST_TASK_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), UpdateTaskRequest.class)
                .exchange()
                .expectStatus().isNotFound();
    }
}
