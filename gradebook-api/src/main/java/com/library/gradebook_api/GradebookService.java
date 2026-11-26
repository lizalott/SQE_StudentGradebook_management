package com.library.gradebookapi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.library.models.Student;

@Service
public class GradebookService {
    private final Map<String, Student> students = new LinkedHashMap<>();

    public synchronized Student addStudent(Student s) {
        if (students.containsKey(s.getStudentId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student ID already exists");
        }
        students.put(s.getStudentId(), s);
        return s;
    }

    public synchronized List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    public synchronized Student getStudent(String id) {
        Student s = students.get(id);
        if (s == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown Student ID: " + id);
        return s;
    }

    public synchronized Student addScore(String id, double score) {
        Student s = getStudent(id);
        try {
            s.addScore(score);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return s;
    }

    public static String letterGrade(double average) {
        if (average >= 90) return "A";
        if (average >= 80) return "B";
        if (average >= 70) return "C";
        if (average >= 60) return "D";
        return "F";
    }

    public synchronized void reset() {
        students.clear();
    }
}