package com.example.skillboxsecondtask.event;

import com.example.skillboxsecondtask.model.Student;
import org.springframework.context.event.EventListener;

public class StudentEventHandler {

    @EventListener
    public void handleStudentCreated(StudentCreatedEvent event) {
        Student student = event.getStudent();
        System.out.println("Created student: " + student.getFirstName() + " " + student.getLastName() + ", age: "
        + student.getAge() + ", id: " + student.getId());
    }

    @EventListener
    public void handleStudentDeleted(StudentDeletedEvent event) {
        Long studentId = event.getStudentId();
        System.out.println("Deleted student with id: " + studentId);
    }
}
