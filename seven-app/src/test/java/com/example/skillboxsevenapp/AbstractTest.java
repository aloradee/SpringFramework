package com.example.skillboxsevenapp;

import com.example.skillboxsevenapp.model.Task;
import com.example.skillboxsevenapp.model.User;
import com.example.skillboxsevenapp.model.enums.TaskStatus;
import com.example.skillboxsevenapp.repository.TaskRepository;
import com.example.skillboxsevenapp.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@SpringBootTest
@Testcontainers
@AutoConfigureWebTestClient
public abstract class AbstractTest {

    protected static final String FIRST_USER_ID = UUID.randomUUID().toString();
    protected static final String SECOND_USER_ID = UUID.randomUUID().toString();
    protected static final String THIRD_USER_ID = UUID.randomUUID().toString();

    protected static final String FIRST_TASK_ID = UUID.randomUUID().toString();
    protected static final String SECOND_TASK_ID = UUID.randomUUID().toString();

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer(DockerImageName.parse("mongo:6.0.8"))
            .withReuse(true);

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    protected WebTestClient webTestClient;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected TaskRepository taskRepository;

    @BeforeEach
    public void setup() {
        taskRepository.deleteAll().block();
        userRepository.deleteAll().block();

        List<User> users = List.of(
                new User(FIRST_USER_ID, "John Doe", "john@example.com"),
                new User(SECOND_USER_ID, "Jane Smith", "jane@example.com"),
                new User(THIRD_USER_ID, "Bob Johnson", "bob@example.com")
        );

        userRepository.saveAll(users).collectList().block();

        List<Task> tasks = List.of(
                new Task(
                        FIRST_TASK_ID,
                        "First Task",
                        "Description of first task",
                        Instant.now().minusSeconds(3600),
                        Instant.now().minusSeconds(1800),
                        TaskStatus.TODO,
                        FIRST_USER_ID,
                        SECOND_USER_ID,
                        new HashSet<>(),
                        null,
                        null,
                        new HashSet<>()
                ),
                new Task(
                        SECOND_TASK_ID,
                        "Second Task",
                        "Description of second task",
                        Instant.now().minusSeconds(7200),
                        Instant.now().minusSeconds(3600),
                        TaskStatus.IN_PROGRESS,
                        SECOND_USER_ID,
                        THIRD_USER_ID,
                        new HashSet<>(Collections.singleton(FIRST_USER_ID)),
                        null,
                        null,
                        new HashSet<>()
                )
        );

        taskRepository.saveAll(tasks).collectList().block();
    }

    @AfterEach
    public void afterEach() {
        taskRepository.deleteAll().block();
        userRepository.deleteAll().block();
    }
}