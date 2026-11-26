package com.library.gradebook_api;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class GradebookController {
    private final GradebookService service;

    public GradebookController(GradebookService service) {
        this.service = service;
    }

    // 1. POST /students
    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public Student addStudent(@RequestBody Map<String, Object> body) {
        String id = text(body, "studentId");
        String name = text(body, "name");
        return service.addStudent(new Student(id, name));
    }

    // 2. GET /students
    @GetMapping("/students")
    public List<Student> getAllStudents() {
        return service.getAllStudents();
    }

    // 3. GET /students/{id}
    @GetMapping("/students/{id}")
    public Student getStudent(@PathVariable String id) {
        return service.getStudent(id);
    }

    // 4. POST /students/{id}/scores
    @PostMapping("/students/{id}/scores")
    public Student addScore(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Object scoreObj = body.get("score");
        if (!(scoreObj instanceof Number n)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "score must be a number");
        }
        return service.addScore(id, n.doubleValue());
    }

    // 5. GET /students/{id}/average
    @GetMapping("/students/{id}/average")
    public Map<String, Object> getAverage(@PathVariable String id) {
        Student s = service.getStudent(id);
        if (s.getAssessmentScores().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No scores available");
        }
        double sum = 0;
        for (Double score : s.getAssessmentScores()) sum += score;
        double avg = sum / s.getAssessmentScores().size();
        return Map.of("studentId", id, "average", avg);
    }

    // 6. GET /students/{id}/grade
    @GetMapping("/students/{id}/grade")
    public Map<String, Object> getGrade(@PathVariable String id) {
        Student s = service.getStudent(id);
        if (s.getAssessmentScores().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No scores available");
        }
        double sum = 0;
        for (Double score : s.getAssessmentScores()) sum += score;
        double avg = sum / s.getAssessmentScores().size();
        String grade = GradebookService.letterGrade(avg);
        return Map.of("studentId", id, "grade", grade);
    }

    private static String text(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (!(v instanceof String s) || s.isBlank())
            throw new ApiException(HttpStatus.BAD_REQUEST, key + " is required");
        return s;
    }

    public GradebookService getService() {
        return service;
    }
}