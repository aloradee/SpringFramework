package com.example.skillboxsecondtask.command;

import com.example.skillboxsecondtask.model.Student;
import com.example.skillboxsecondtask.service.StudentService;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.Collection;
import java.util.stream.Collectors;

@ShellComponent
public class StudentCommands {


    private final StudentService studentService;

    public StudentCommands(StudentService studentService) {
        this.studentService = studentService;
    }

    @ShellMethod(key = "student-add", value = "Add a new student")
    public String addStudent(
            @ShellOption(help = "Student's first name") String firstName,
            @ShellOption(help = "Student's last name") String lastName,
            @ShellOption(help = "Student's age") int age
    ) {
        Student student = studentService.addStudent(firstName, lastName, age);
        return String.format(
                "Student added: ID=%d, %s %s, age=%d",
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getAge()
        );
    }

    @ShellMethod(key = "students-list", value = "Show all students")
    public String listStudents() {
        Collection<Student> students = studentService.getAllStudents();
        if(students.isEmpty()) {
            return "No students found";
        }

        return students.stream()
                .map(student -> String.format("%d: %s %s, age %d",
                        student.getId(), student.getFirstName(), student.getLastName(), student.getAge()))
                .collect(Collectors.joining("\n"));
    }

    @ShellMethod(key = "student-remove", value = "Remove student by ID")
    public String removeStudent(@ShellOption(help = "Student's id") Long id) {
        boolean removed = studentService.removeStudent(id);
        if(removed) {
            return String.format("Student with ID=%d successfully removed", id);
        } else {
            return String.format("Student with ID=%d not found", id);
        }
    }

    @ShellMethod(key = "students-clear", value = "Remove all students")
    public String clearAllStudents() {
        int size = studentService.getAllStudents().size();
        studentService.clearAllStudents();
        return String.format("All students (%d) have been removed", size);
    }

}
