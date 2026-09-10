package com.example.demo.dto;

import lombok.Data;

@Data
public class Student {
    String studentId;
    String name;
    String gender;
    Integer age;
    String className;
    String phone;
    String address;
    String photoUrl;
}