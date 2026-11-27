package com.library.gradebookapi;

public class Student {
    private String studentId;
    private String name;
    private java.util.List<Double> assessmentScores = new java.util.ArrayList<>(); // <-- Make sure this is initialized!

    public Student() {}

    public Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public java.util.List<Double> getAssessmentScores() { return assessmentScores; }

       public void addScore(double score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score out of bounds");
        }
        // THIS IS THE MISSING LOGIC:
        if (assessmentScores.size() >= 6) {
            throw new IllegalArgumentException("Maximum of 6 scores allowed");
        }
        assessmentScores.add(score);
    }
}