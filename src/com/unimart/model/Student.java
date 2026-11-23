package com.unimart.model;

import java.sql.Timestamp;

public class Student {

    private int studentId;
    private String name;
    private String email;
    private String password;
    private Timestamp createdAt;

    public Student() {
    }

    public Student(int studentId, String name, String email,
                   String password, Timestamp createdAt) {

        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
    }

    public Student(String name, String email, String password) {
        this(0, name, email, password, null);
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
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

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Student[ID=" + studentId +
                ", Name='" + name +
                "', Email='" + email + "']";
    }
}
