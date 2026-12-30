
package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.LearningProgress;
import com.example.demo.LearningProgressRepository;
import com.example.demo.Student;

@Service
public class LearningProgressService {

    private final LearningProgressRepository progressRepository;

    public LearningProgressService(
            LearningProgressRepository progressRepository) {

        this.progressRepository = progressRepository;
    }

    // Get student learning progress
    public List<LearningProgress> getStudentProgress(String email) {

        return progressRepository.findByStudentEmail(email);
    }

    // Initialize learning topics
    public void initializeProgress(String email, Student student) {

        // Core Java
        addTopics(email, "Core Java", student.getJavaLevel(), false,
                List.of(
                        "Java Basics",
                        "Variables and Data Types",
                        "Methods and Arrays",
                        "Exception Handling",
                        "Collections Framework"
                ));

        // OOP
        addTopics(email, "OOP", student.getOopsLevel(), false,
                List.of(
                        "Classes and Objects",
                        "Inheritance",
                        "Polymorphism",
                        "Abstraction",
                        "Encapsulation"
                ));

        // SQL - Include revision even at Advanced level
        System.out.println("DEBUG SQL LEVEL: " + student.getSqlLevel());
        addTopics(email, "SQL and MySQL", student.getSqlLevel(), true,
                List.of(
                        "SQL Basics",
                        "SELECT Queries",
                        "Joins",
                        "Subqueries",
                        "Database Normalization"
                ));

        // HTML and CSS
        addTopics(email, "HTML and CSS", student.getHtmlLevel(), false,
                List.of(
                        "HTML Structure",
                        "HTML Forms",
                        "CSS Selectors",
                        "Flexbox and Grid",
                        "Responsive Design"
                ));

        // Spring Boot
        addTopics(email, "Spring Boot", student.getSpringLevel(), false,
                List.of(
                        "Spring Boot Basics",
                        "Controllers",
                        "REST APIs",
                        "Spring Data JPA",
                        "Database Integration"
                ));
    }

    // Add topics without creating duplicates
    private void addTopics(
            String email,
            String skillName,
            String level,
            boolean includeAdvanced,
            List<String> topics) {

        if (level == null) {
            return;
        }

        if (level.equals("Advanced") && !includeAdvanced) {
            return;
        }

        for (String topic : topics) {

            boolean exists = progressRepository
                    .findByStudentEmailAndTopic(email, topic)
                    .isPresent();

            if (!exists) {

                LearningProgress progress = new LearningProgress();

                progress.setStudentEmail(email);
                progress.setSkillName(skillName);
                progress.setTopic(topic);
                progress.setCompleted(false);

                progressRepository.save(progress);
            }
        }
    }

    // Update topic completion status
    public void updateCompletion(
            String email,
            Long progressId,
            boolean completed) {

        LearningProgress progress = progressRepository
                .findById(progressId)
                .orElseThrow(() ->
                        new RuntimeException("Topic not found"));

        if (!email.equals(progress.getStudentEmail())) {
            throw new RuntimeException("Access denied");
        }

        progress.setCompleted(completed);

        progressRepository.save(progress);
    }
}
