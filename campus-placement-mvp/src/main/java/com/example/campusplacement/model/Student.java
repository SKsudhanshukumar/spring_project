package com.example.campusplacement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String name;
    @Email @NotBlank @Column(unique = true) private String email;
    @NotBlank private String department;
    @DecimalMin("0.0") @DecimalMax("10.0") private double cgpa;
    // Store as comma-separated values for this beginner MVP; normalize into a Skill table later.
    private String skills = "";
    private boolean placed;

    public Student() {}
    public Student(String name, String email, String department, double cgpa, String skills, boolean placed) {
        this.name=name; this.email=email; this.department=department; this.cgpa=cgpa; this.skills=skills; this.placed=placed;
    }
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getDepartment(){return department;} public void setDepartment(String department){this.department=department;}
    public double getCgpa(){return cgpa;} public void setCgpa(double cgpa){this.cgpa=cgpa;}
    public String getSkills(){return skills;} public void setSkills(String skills){this.skills=skills;}
    public boolean isPlaced(){return placed;} public void setPlaced(boolean placed){this.placed=placed;}
}
