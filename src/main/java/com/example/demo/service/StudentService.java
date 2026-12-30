package com.example.demo.service;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.Student;
import com.example.demo.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Student Registration
    public Student registerStudent(Student student) {

        student.setPassword(
                passwordEncoder.encode(student.getPassword())
        );

        return studentRepository.save(student);
    }

    // Student Login
    public boolean loginStudent(String email, String password) {

        Optional<Student> student =
                studentRepository.findByEmail(email);

        if (student.isPresent()) {
            return passwordEncoder.matches(
                    password,
                    student.get().getPassword()
            );
        }

        return false;
    }

    // Find Student by Email
    public Student getStudentByEmail(String email) {

        return studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));
    }

    // Save Career Goal
    public void updateCareerGoal(String email, String career) {

        Student student = getStudentByEmail(email);

        student.setCareerGoal(career);

        studentRepository.save(student);
    }

    // Save Skill Assessment
    public void saveAssessment(
            String email,
            String javaLevel,
            String oopsLevel,
            String sqlLevel,
            String htmlLevel,
            String springLevel) {

        Student student = getStudentByEmail(email);

        student.setJavaLevel(javaLevel);
        student.setOopsLevel(oopsLevel);
        student.setSqlLevel(sqlLevel);
        student.setHtmlLevel(htmlLevel);
        student.setSpringLevel(springLevel);

        studentRepository.save(student);
    }
    // Update Student Password
public void updatePassword(String email, String newPassword) {

    Student student = getStudentByEmail(email);

    student.setPassword(
            passwordEncoder.encode(newPassword)
    );

    studentRepository.save(student);
}
}