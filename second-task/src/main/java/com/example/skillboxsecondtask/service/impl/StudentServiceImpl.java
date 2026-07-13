package com.example.skillboxsecondtask.service.impl;

import com.example.skillboxsecondtask.event.StudentCreatedEvent;
import com.example.skillboxsecondtask.event.StudentDeletedEvent;
import com.example.skillboxsecondtask.model.Student;
import com.example.skillboxsecondtask.service.StudentService;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class StudentServiceImpl implements StudentService {
    private final Map<Long, Student> repository = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);
    private final ApplicationEventPublisher eventPublisher;

    public StudentServiceImpl(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Student addStudent(String firstName, String lastName, int age) {
        Long id = idGenerator.incrementAndGet();
        Student student = new Student(id, firstName, lastName, age);
        repository.put(id, student);
        eventPublisher.publishEvent(new StudentCreatedEvent(this, student));
        return student;
    }

    @Override
    public Collection<Student> getAllStudents() {
        return repository.values();
    }

    @Override
    public boolean removeStudent(Long id) {
        Student removed = repository.remove(id);
        if(removed!= null) {
            eventPublisher.publishEvent(new StudentDeletedEvent(this, id));
            return true;
        }
        return false;
    }

    @Override
    public void clearAllStudents() {
        repository.clear();
    }

    @Override
    public void initializeSampleData() {
        addStudent("Initial", "Student1", 20);
        addStudent("Initial", "Student2", 22);
    }
}
