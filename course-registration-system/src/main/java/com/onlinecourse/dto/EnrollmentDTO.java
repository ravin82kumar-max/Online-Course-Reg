package com.onlinecourse.dto;

import java.time.LocalDateTime;
public class EnrollmentDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    private String status;
    private Double completionPercentage;
    private LocalDateTime enrollmentDate;
    private LocalDateTime completionDate;
    private Boolean certificateEarned;

    public EnrollmentDTO() {}

    public EnrollmentDTO(Long id, Long studentId, String studentName, Long courseId, String courseName,
                         String status, Double completionPercentage, LocalDateTime enrollmentDate,
                         LocalDateTime completionDate, Boolean certificateEarned) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseId = courseId;
        this.courseName = courseName;
        this.status = status;
        this.completionPercentage = completionPercentage;
        this.enrollmentDate = enrollmentDate;
        this.completionDate = completionDate;
        this.certificateEarned = certificateEarned;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(Double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public LocalDateTime getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDateTime enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public LocalDateTime getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDateTime completionDate) {
        this.completionDate = completionDate;
    }

    public Boolean getCertificateEarned() {
        return certificateEarned;
    }

    public void setCertificateEarned(Boolean certificateEarned) {
        this.certificateEarned = certificateEarned;
    }
}
