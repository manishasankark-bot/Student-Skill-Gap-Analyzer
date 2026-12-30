package com.example.demo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String password;
    private String department;
    private String yearOfStudy;

    // Career Goal
    private String careerGoal;

    // Assessment Results
    private String javaLevel;
    private String oopsLevel;
    private String sqlLevel;
    private String htmlLevel;
    private String springLevel;

    public Student() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = yearOfStudy;
    }

    public String getCareerGoal() {
        return careerGoal;
    }

    public void setCareerGoal(String careerGoal) {
        this.careerGoal = careerGoal;
    }

    public String getJavaLevel() {
        return javaLevel;
    }

    public void setJavaLevel(String javaLevel) {
        this.javaLevel = javaLevel;
    }

    public String getOopsLevel() {
        return oopsLevel;
    }

    public void setOopsLevel(String oopsLevel) {
        this.oopsLevel = oopsLevel;
    }

    public String getSqlLevel() {
        return sqlLevel;
    }

    public void setSqlLevel(String sqlLevel) {
        this.sqlLevel = sqlLevel;
    }

    public String getHtmlLevel() {
        return htmlLevel;
    }

    public void setHtmlLevel(String htmlLevel) {
        this.htmlLevel = htmlLevel;
    }

    public String getSpringLevel() {
        return springLevel;
    }

    public void setSpringLevel(String springLevel) {
        this.springLevel = springLevel;
    }
}