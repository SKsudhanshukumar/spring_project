package com.example.campusplacement.repository;
import com.example.campusplacement.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
public interface JobRepository extends JpaRepository<Job, Long> {}
