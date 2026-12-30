package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningProgressRepository
        extends JpaRepository<LearningProgress, Long> {

    // Find all progress records for a student
    List<LearningProgress> findByStudentEmail(String studentEmail);

    // Find a particular learning topic
    Optional<LearningProgress> findByStudentEmailAndTopic(
            String studentEmail,
            String topic
    );
}