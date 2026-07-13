package com.example.skillboxsecondtask.config;

import com.example.skillboxsecondtask.service.StudentService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private boolean initializeSampleData = false;

    public boolean isInitializeSampleData() {
        return initializeSampleData;
    }

    public void setInitializeSampleData(boolean initializeSampleData) {
        this.initializeSampleData = initializeSampleData;
    }

    @Bean
    public CommandLineRunner initializeData(StudentService studentService) {
        return args -> {
            if (initializeSampleData) {
                System.out.println(">>> Инициализация начальных данных...");
                studentService.initializeSampleData();
                System.out.println(">>> Инициализация завершена");
            }
        };
    }
}