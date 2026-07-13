package com.example.skillboxsevenapp.repository;

import com.example.skillboxsevenapp.model.User;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveMongoRepository<User, String> {
    Flux<User> findByIdIn(Iterable<String> ids);
    Mono<User> findByUsername(String username);
}
