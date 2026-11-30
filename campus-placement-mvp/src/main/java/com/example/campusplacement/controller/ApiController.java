package com.example.campusplacement.controller;

import com.example.campusplacement.model.Job;
import com.example.campusplacement.model.Student;
import com.example.campusplacement.model.JobApplication;
import com.example.campusplacement.repository.JobApplicationRepository;
import com.example.campusplacement.repository.JobRepository;
import com.example.campusplacement.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final StudentRepository students;
    private final JobRepository jobs;
    private final JobApplicationRepository applications;
    public ApiController(StudentRepository students, JobRepository jobs, JobApplicationRepository applications) { this.students=students; this.jobs=jobs; this.applications=applications; }

    @GetMapping("/students") public List<Student> allStudents(){ return students.findAll(); }
    @PostMapping("/students") @ResponseStatus(HttpStatus.CREATED)
    public Student addStudent(@Valid @RequestBody Student student){ student.setId(null); return students.save(student); }
    @PutMapping("/students/{id}") public Student updateStudent(@PathVariable Long id, @Valid @RequestBody Student input){
        Student s=students.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found"));
        s.setName(input.getName()); s.setEmail(input.getEmail()); s.setDepartment(input.getDepartment()); s.setCgpa(input.getCgpa()); s.setSkills(input.getSkills()); s.setPlaced(input.isPlaced()); return students.save(s);
    }
    @DeleteMapping("/students/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id){ if(!students.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); if(!applications.findByStudentId(id).isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Student has applications; keep the record to preserve placement history"); students.deleteById(id); }

    @GetMapping("/jobs") public List<Job> allJobs(){ return jobs.findAll(); }
    @PostMapping("/jobs") @ResponseStatus(HttpStatus.CREATED)
    public Job addJob(@Valid @RequestBody Job job){ job.setId(null); return jobs.save(job); }
    @DeleteMapping("/jobs/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteJob(@PathVariable Long id){ if(!jobs.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND); if(!applications.findByJobId(id).isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Job has applications; keep the opening to preserve application history"); jobs.deleteById(id); }

    @GetMapping("/students/{id}/matches") public List<Map<String,Object>> matches(@PathVariable Long id){
        Student student=students.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found"));
        Set<String> skills=skillSet(student.getSkills());
        return jobs.findAll().stream().map(job->{
            Set<String> required=skillSet(job.getRequiredSkills());
            List<String> matched=required.stream().filter(skills::contains).sorted().collect(Collectors.toList());
            List<String> missing=required.stream().filter(s->!skills.contains(s)).sorted().collect(Collectors.toList());
            boolean eligible=student.getCgpa()>=job.getMinCgpa();
            double match=required.isEmpty()?100.0:Math.round((matched.size()*100.0/required.size())*10.0)/10.0;
            Map<String,Object> result=new LinkedHashMap<>(); result.put("job",job); result.put("eligibleByCgpa",eligible); result.put("skillMatchPercent",match); result.put("matchedSkills",matched); result.put("missingSkills",missing); result.put("recommended",eligible && (required.isEmpty() || match>=50)); return result;
        }).collect(Collectors.toList());
    }
    @GetMapping("/dashboard") public Map<String,Object> dashboard(){
        List<Student> list=students.findAll(); long placed=list.stream().filter(Student::isPlaced).count();
        Map<String,Object> m=new LinkedHashMap<>(); m.put("totalStudents",list.size()); m.put("totalJobs",jobs.count()); m.put("placedStudents",placed); m.put("placementRate",list.isEmpty()?0:Math.round(placed*1000.0/list.size())/10.0); return m;
    }
    @PostMapping("/students/{studentId}/jobs/{jobId}/apply") @ResponseStatus(HttpStatus.CREATED)
    public JobApplication apply(@PathVariable Long studentId, @PathVariable Long jobId){
        Student student=students.findById(studentId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found"));
        Job job=jobs.findById(jobId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found"));
        if(student.isPlaced()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Already placed students cannot apply in this demo");
        if(student.getCgpa()<job.getMinCgpa()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Student does not meet minimum CGPA");
        if(applications.existsByStudentIdAndJobId(studentId,jobId)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Already applied to this job");
        JobApplication application=new JobApplication(); application.setStudent(student); application.setJob(job); return applications.save(application);
    }
    @GetMapping("/students/{studentId}/applications")
    public List<JobApplication> studentApplications(@PathVariable Long studentId){
        if(!students.existsById(studentId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found");
        return applications.findByStudentId(studentId);
    }
    @GetMapping("/jobs/{jobId}/applications")
    public List<JobApplication> jobApplications(@PathVariable Long jobId){
        if(!jobs.existsById(jobId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found");
        return applications.findByJobId(jobId);
    }
    @PatchMapping("/applications/{applicationId}/status")
    public JobApplication updateApplicationStatus(@PathVariable Long applicationId, @RequestBody Map<String,String> body){
        JobApplication application=applications.findById(applicationId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found"));
        String status=body.getOrDefault("status","").trim().toUpperCase(Locale.ROOT);
        Set<String> allowed=Set.of("APPLIED","SHORTLISTED","INTERVIEW","REJECTED","SELECTED");
        if(!allowed.contains(status)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Status must be APPLIED, SHORTLISTED, INTERVIEW, REJECTED or SELECTED");
        application.setStatus(status);
        if("SELECTED".equals(status)) { application.getStudent().setPlaced(true); students.save(application.getStudent()); }
        return applications.save(application);
    }
    @GetMapping("/analytics/applications")
    public Map<String,Object> applicationAnalytics(){
        List<JobApplication> all=applications.findAll(); Map<String,Long> byStatus=new TreeMap<>();
        for(JobApplication a:all) byStatus.merge(a.getStatus(),1L,Long::sum);
        Map<String,Object> result=new LinkedHashMap<>(); result.put("totalApplications",all.size()); result.put("statusBreakdown",byStatus); result.put("activeJobs",jobs.count()); return result;
    }
    private Set<String> skillSet(String raw){ if(raw==null||raw.isBlank()) return new HashSet<>(); return Arrays.stream(raw.split(",")).map(String::trim).map(String::toLowerCase).filter(s->!s.isBlank()).collect(Collectors.toSet()); }
}
