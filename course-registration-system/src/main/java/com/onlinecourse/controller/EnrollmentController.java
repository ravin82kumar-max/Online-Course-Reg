package com.onlinecourse.controller;

import com.onlinecourse.dto.EnrollmentDTO;
import com.onlinecourse.entity.Enrollment;
import com.onlinecourse.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> enrollStudent(@RequestParam Long studentId, @RequestParam Long courseId) {
        try {
            Enrollment enrollment = enrollmentService.enrollStudent(studentId, courseId);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("Successfully enrolled in course", enrollment));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(new ApiResponse("Enrollment failed: " + e.getMessage(), null));
        }
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<?> getStudentEnrollments(@PathVariable Long studentId) {
        try {
            List<EnrollmentDTO> enrollments = enrollmentService.getStudentEnrollments(studentId);
            return ResponseEntity.ok(new ApiResponse("Student enrollments retrieved", enrollments));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('INSTRUCTOR') or hasRole('ADMIN')")
    public ResponseEntity<?> getCourseEnrollments(@PathVariable Long courseId) {
        try {
            List<EnrollmentDTO> enrollments = enrollmentService.getCourseEnrollments(courseId);
            return ResponseEntity.ok(new ApiResponse("Course enrollments", enrollments));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{enrollmentId}")
    public ResponseEntity<?> getEnrollment(@PathVariable Long enrollmentId) {
        try {
            EnrollmentDTO enrollment = enrollmentService.getEnrollmentDTO(enrollmentId);
            return ResponseEntity.ok(new ApiResponse("Enrollment retrieved", enrollment));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{enrollmentId}/progress")
    @PreAuthorize("hasRole('STUDENT') or hasRole('INSTRUCTOR')")
    public ResponseEntity<?> updateProgress(@PathVariable Long enrollmentId, @RequestParam Double completionPercentage) {
        try {
            Enrollment enrollment = enrollmentService.updateEnrolmentProgress(enrollmentId, completionPercentage);
            return ResponseEntity.ok(new ApiResponse("Progress updated", enrollment));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{enrollmentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> dropCourse(@PathVariable Long enrollmentId) {
        try {
            enrollmentService.dropCourse(enrollmentId);
            return ResponseEntity.ok(new ApiResponse("Course dropped", null));
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("Error: " + e.getMessage(), null));
        }
    }

    public static class ApiResponse {
        public String message;
        public Object data;

        public ApiResponse(String message, Object data) {
            this.message = message;
            this.data = data;
        }

        public String getMessage() { return message; }
        public Object getData() { return data; }
    }
}
