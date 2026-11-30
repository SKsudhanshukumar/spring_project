package com.example.campusplacement.config;

import com.example.campusplacement.model.Job;
import com.example.campusplacement.model.Student;
import com.example.campusplacement.repository.JobRepository;
import com.example.campusplacement.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {
    @Bean CommandLineRunner loadDemoData(StudentRepository students, JobRepository jobs) {
        return args -> {
            if(students.count()==0){
                students.save(new Student("Aarav Sharma","aarav@example.com","CSE",8.2,"java,sql,spring boot,html",false));
                students.save(new Student("Meera Singh","meera@example.com","CSE",7.4,"python,sql,machine learning,pandas",true));
                students.save(new Student("Kabir Verma","kabir@example.com","IT",6.8,"java,html,css,javascript",false));
            }
            if(jobs.count()==0){
                jobs.save(new Job("TechNova","Java Developer",7.0,"java,spring boot,sql"));
                jobs.save(new Job("DataNest","Junior Data Analyst",6.5,"python,sql,pandas"));
                jobs.save(new Job("CloudCore","Graduate Trainee",7.5,"java,sql,communication"));
            }
        };
    }
}
