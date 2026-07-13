package com.example.skillboxsecondtask.service;

import com.example.skillboxsecondtask.model.Student;

import java.util.Collection;

public interface StudentService {

    Student addStudent(String firstName, String lastName, int age);
    Collection<Student> getAllStudents();
    boolean removeStudent(Long id);
    void clearAllStudents();

    void initializeSampleData();
}
