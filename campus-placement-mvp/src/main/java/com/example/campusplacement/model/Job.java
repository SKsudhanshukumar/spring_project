package com.example.campusplacement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
public class Job {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String company;
    @NotBlank private String title;
    @DecimalMin("0.0") @DecimalMax("10.0") private double minCgpa;
    private String requiredSkills = "";

    public Job() {}
    public Job(String company, String title, double minCgpa, String requiredSkills) {
        this.company=company; this.title=title; this.minCgpa=minCgpa; this.requiredSkills=requiredSkills;
    }
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getCompany(){return company;} public void setCompany(String company){this.company=company;}
    public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
    public double getMinCgpa(){return minCgpa;} public void setMinCgpa(double minCgpa){this.minCgpa=minCgpa;}
    public String getRequiredSkills(){return requiredSkills;} public void setRequiredSkills(String requiredSkills){this.requiredSkills=requiredSkills;}
}
