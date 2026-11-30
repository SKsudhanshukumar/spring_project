package com.example.campusplacement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "job_id"}))
public class JobApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "student_id")
    private Student student;
    @ManyToOne(optional = false) @JoinColumn(name = "job_id")
    private Job job;
    private String status = "APPLIED";
    private LocalDateTime appliedAt = LocalDateTime.now();
    public JobApplication() {}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Student getStudent(){return student;} public void setStudent(Student student){this.student=student;}
    public Job getJob(){return job;} public void setJob(Job job){this.job=job;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public LocalDateTime getAppliedAt(){return appliedAt;} public void setAppliedAt(LocalDateTime appliedAt){this.appliedAt=appliedAt;}
}
