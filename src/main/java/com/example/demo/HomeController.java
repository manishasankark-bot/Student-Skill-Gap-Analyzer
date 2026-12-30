package com.example.demo;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.service.LearningProgressService;
import com.example.demo.service.StudentService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final StudentService studentService;
    private final LearningProgressService learningProgressService;

    public HomeController(StudentService studentService,
                          LearningProgressService learningProgressService) {
        this.studentService = studentService;
        this.learningProgressService = learningProgressService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String saveStudent(@ModelAttribute Student student, Model model) {
        studentService.registerStudent(student);
        model.addAttribute("message", "Registration Successful!");
        return "success";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String checkLogin(@ModelAttribute Student student,
                             Model model,
                             HttpSession session) {

        String email = student.getEmail().trim();

        boolean success = studentService.loginStudent(
                email, student.getPassword());

        if (success) {
            session.setAttribute("studentEmail", email);
            return "redirect:/dashboard";
        }

        model.addAttribute("message", "Invalid Email or Password!");
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {

        String email = (String) session.getAttribute("studentEmail");

        if (email == null) {
            return "redirect:/login";
        }

        Student student = studentService.getStudentByEmail(email);

        if (student == null) {
            return "redirect:/login";
        }

        List<LearningProgress> progressList =
                learningProgressService.getStudentProgress(email);

        long total = progressList.size();

        long completed = progressList.stream()
                .filter(item->item.isCompleted())
                .count();

        double percentage = total == 0 ? 0 :
                (completed * 100.0) / total;

        model.addAttribute("studentName", student.getName());
        model.addAttribute("careerGoal", student.getCareerGoal());
       
        List<String> recommendedSkills = new ArrayList<>();

        String career = student.getCareerGoal();

        if (career != null) {
            switch (career) {
                case "Java Developer":
                    recommendedSkills.add("Core Java");
                    recommendedSkills.add("Object-Oriented Programming");
                    recommendedSkills.add("SQL and MySQL");
                    recommendedSkills.add("Spring Boot");
                    recommendedSkills.add("REST API");
                    break;

                case "Python Developer":
                    recommendedSkills.add("Python Basics");
                    recommendedSkills.add("OOP in Python");
                    recommendedSkills.add("Data Structures");
                    recommendedSkills.add("Django");
                    recommendedSkills.add("REST API");
                    break;

                case "Web Developer":
                    recommendedSkills.add("HTML");
                    recommendedSkills.add("CSS");
                    recommendedSkills.add("JavaScript");
                    recommendedSkills.add("React");
                    recommendedSkills.add("Responsive Design");
                    break;

                case "Data Analyst":
                    recommendedSkills.add("Python");
                    recommendedSkills.add("SQL");
                    recommendedSkills.add("Excel");
                    recommendedSkills.add("Power BI");
                    recommendedSkills.add("Data Visualization");
                    break;

                case "Data Scientist":
                    recommendedSkills.add("Python");
                    recommendedSkills.add("Statistics");
                    recommendedSkills.add("Machine Learning");
                    recommendedSkills.add("Pandas");
                    recommendedSkills.add("Data Visualization");
                    break;

                case "AI Engineer":
                    recommendedSkills.add("Python");
                    recommendedSkills.add("Machine Learning");
                    recommendedSkills.add("Deep Learning");
                    recommendedSkills.add("Neural Networks");
                    recommendedSkills.add("AI Model Deployment");
                    break;

                case "Software Engineer":
                    recommendedSkills.add("Java");
                    recommendedSkills.add("Data Structures and Algorithms");
                    recommendedSkills.add("OOP");
                    recommendedSkills.add("DBMS");
                    recommendedSkills.add("Software Testing");
                    break;

                default:
                    break;
            }
        }

        model.addAttribute("recommendedSkills", recommendedSkills);
        model.addAttribute("total", total);
        model.addAttribute("completed", completed);
        model.addAttribute("percentage", percentage);
        // Individual Skill Progress

List<String> skills = List.of(
        "Core Java",
        "OOP",
        "SQL and MySQL",
        "HTML and CSS",
        "Spring Boot"
);

List<Map<String, Object>> skillProgress = new ArrayList<>();

for (String skill : skills) {

    List<LearningProgress> skillTopics = progressList.stream()
            .filter(p -> skill.equals(p.getSkillName()))
            .toList();

    long skillTotal = skillTopics.size();

    long skillCompleted = skillTopics.stream()
            .filter(p -> p.isCompleted())
            .count();

    double skillPercentage = skillTotal == 0 ? 0 :
            (skillCompleted * 100.0) / skillTotal;

    Map<String, Object> data = new LinkedHashMap<>();

    data.put("name", skill);
    data.put("total", skillTotal);
    data.put("completed", skillCompleted);
    data.put("percentage", skillPercentage);
   
    skillProgress.add(data);
}

model.addAttribute("skillProgress", skillProgress);

        return "dashboard";
    }

    @GetMapping("/career")
    public String career() {
        return "career";
    }

    @PostMapping("/career")
    public String saveCareer(@RequestParam("career") String career,
                             Model model,
                             HttpSession session) {

        String email = (String) session.getAttribute("studentEmail");

        if (email == null) {
            return "redirect:/login";
        }

        studentService.updateCareerGoal(email, career);

        model.addAttribute("message",
                "Your Career Goal: " + career + " selected successfully!");

        return "success";
    }

    @GetMapping("/assessment")
    public String assessment() {
        return "assessment";
    }

    @PostMapping("/assessment")
    public String submitAssessment(
            @RequestParam("java") String javaLevel,
            @RequestParam("oops") String oopsLevel,
            @RequestParam("sql") String sqlLevel,
            @RequestParam("html") String htmlLevel,
            @RequestParam("spring") String springLevel,
            Model model,
            HttpSession session) {

        String email = (String) session.getAttribute("studentEmail");

        if (email == null) {
            return "redirect:/login";
        }

        studentService.saveAssessment(
                email, javaLevel, oopsLevel, sqlLevel, htmlLevel, springLevel);

        Student savedStudent = studentService.getStudentByEmail(email);

        if (savedStudent == null) {
            return "redirect:/login";
        }

        learningProgressService.initializeProgress(email, savedStudent);

        List<String> improveSkills = new ArrayList<>();

        if (!javaLevel.equals("Advanced")) {
            improveSkills.add("Core Java");
        }

        if (!oopsLevel.equals("Advanced")) {
            improveSkills.add("Object Oriented Programming");
        }
       
        improveSkills.add("SQL and MySQL - Revision");
        

        if (!htmlLevel.equals("Advanced")) {
            improveSkills.add("HTML and CSS");
        }

        if (!springLevel.equals("Advanced")) {
            improveSkills.add("Spring Boot");
        }

        model.addAttribute("javaLevel", javaLevel);
        model.addAttribute("oopsLevel", oopsLevel);
        model.addAttribute("sqlLevel", sqlLevel);
        model.addAttribute("htmlLevel", htmlLevel);
        model.addAttribute("springLevel", springLevel);
        model.addAttribute("improveSkills", improveSkills);

        return "assessment-result";
    }
     @GetMapping("/roadmap")
public String roadmap(Model model, HttpSession session) {

    String email = (String) session.getAttribute("studentEmail");

    if (email == null) {
        return "redirect:/login";
    }

    Student student = studentService.getStudentByEmail(email);

    if (student == null) {
        return "redirect:/login";
    }

    List<LearningProgress> progressList =
            learningProgressService.getStudentProgress(email);

    model.addAttribute("student", student);
    model.addAttribute("progressList", progressList);

    return "roadmap";
}
    
    @GetMapping("/progress")
    public String progress(Model model, HttpSession session) {

        String email = (String) session.getAttribute("studentEmail");

        if (email == null) {
            return "redirect:/login";
        }

        List<LearningProgress> progressList =
                learningProgressService.getStudentProgress(email);

        long total = progressList.size();

        long completed = progressList.stream()
                .filter(item ->item.isCompleted())
                .count();

        double percentage = total == 0 ? 0 :
                (completed * 100.0) / total;

        model.addAttribute("progressList", progressList);
        model.addAttribute("total", total);
        model.addAttribute("completed", completed);
        model.addAttribute("percentage", percentage);

        return "progress";
    }
    
    @PostMapping("/progress/update")
    public String updateProgress(
            @RequestParam("progressId") Long progressId,
            @RequestParam("completed") boolean completed,
            HttpSession session) {

        String email = (String) session.getAttribute("studentEmail");

        if (email == null) {
            return "redirect:/login";
        }

        learningProgressService.updateCompletion(
                email, progressId, completed);

        return "redirect:/progress";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";

    }
    @GetMapping("/setup-password")
public String setupPasswordPage() {
    return "setup-password";
}

@PostMapping("/setup-password")
public String setupPassword(
        @RequestParam("email") String email,
        @RequestParam("newPassword") String newPassword,
        Model model) {

    try {
        studentService.updatePassword(email, newPassword);
        model.addAttribute("message",
                "Password updated successfully! You can now login.");
        return "success";
    } catch (RuntimeException e) {
        model.addAttribute("message", "Student email not found!");
        return "setup-password";
    }
}
}
