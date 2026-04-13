package com.onlinecourse.controller;

import com.onlinecourse.dto.CourseDTO;
import com.onlinecourse.entity.Course;
import com.onlinecourse.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableCourses() {
        try {
            List<CourseDTO> courses = courseService.getAllAvailableCourses();
            return ResponseEntity.ok(new ApiResponse("Available courses retrieved", courses));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("Error: " + e.getMessage(), null));
        }
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<?> getCourse(@PathVariable Long courseId) {
        try {
            CourseDTO course = courseService.getCourseDTO(courseId);
            return ResponseEntity.ok(new ApiResponse("Course retrieved", course));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchCourses(@RequestParam String keyword) {
        try {
            List<CourseDTO> courses = courseService.searchCourses(keyword);
            return ResponseEntity.ok(new ApiResponse("Search results", courses));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("Search error: " + e.getMessage(), null));
        }
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<?> getCoursesByCategory(@PathVariable String category) {
        try {
            List<CourseDTO> courses = courseService.getCoursesByCategory(category);
            return ResponseEntity.ok(new ApiResponse("Courses in category: " + category, courses));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("Error: " + e.getMessage(), null));
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<?> createCourse(@Valid @RequestBody CourseDTO courseDTO) {
        try {
            // In a real app, get userId from JWT token
            long instructorId = 1; // Placeholder
            Course course = courseService.createCourse(courseDTO, instructorId);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("Course created successfully", course));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("Error creating course: " + e.getMessage(), null));
        }
    }

    @PutMapping("/{courseId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<?> updateCourse(@PathVariable Long courseId, @Valid @RequestBody CourseDTO courseDTO) {
        try {
            Course course = courseService.updateCourse(courseId, courseDTO);
            return ResponseEntity.ok(new ApiResponse("Course updated", course));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{courseId}")
    @PreAuthorize("hasRole('INSTRUCTOR') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteCourse(@PathVariable Long courseId) {
        try {
            courseService.deleteCourse(courseId);
            return ResponseEntity.ok(new ApiResponse("Course deleted", null));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("Error deleting course: " + e.getMessage(), null));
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
