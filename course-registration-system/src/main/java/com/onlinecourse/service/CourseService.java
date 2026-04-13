package com.onlinecourse.service;

import com.onlinecourse.dto.CourseDTO;
import com.onlinecourse.entity.Course;
import com.onlinecourse.entity.User;
import com.onlinecourse.repository.CourseRepository;
import com.onlinecourse.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseService(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public Course createCourse(CourseDTO courseDTO, Long instructorId) {
        User instructor = userRepository.findById(instructorId)
            .orElseThrow(() -> new RuntimeException("Instructor not found"));

        Course course = new Course();
        course.setTitle(courseDTO.getTitle());
        course.setDescription(courseDTO.getDescription());
        course.setCategory(courseDTO.getCategory());
        course.setDuration(courseDTO.getDuration());
        course.setMaxStudents(courseDTO.getMaxStudents());
        course.setInstructor(instructor);
        course.setStartDate(courseDTO.getStartDate());
        course.setEndDate(courseDTO.getEndDate());

        return courseRepository.save(course);
    }

    public CourseDTO getCourseDTO(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        return convertToDTO(course);
    }

    public List<CourseDTO> getAllAvailableCourses() {
        List<Course> courses = courseRepository.findAvailableCourses();
        return courses.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public List<CourseDTO> searchCourses(String keyword) {
        List<Course> courses = courseRepository.searchByKeyword(keyword);
        return courses.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public List<CourseDTO> getCoursesByCategory(String category) {
        List<Course> courses = courseRepository.findByCategory(category);
        return courses.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public Course updateCourse(Long courseId, CourseDTO courseDTO) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        course.setTitle(courseDTO.getTitle());
        course.setDescription(courseDTO.getDescription());
        course.setCategory(courseDTO.getCategory());
        course.setDuration(courseDTO.getDuration());
        course.setMaxStudents(courseDTO.getMaxStudents());
        course.setStartDate(courseDTO.getStartDate());
        course.setEndDate(courseDTO.getEndDate());

        return courseRepository.save(course);
    }

    public void deleteCourse(Long courseId) {
        courseRepository.deleteById(courseId);
    }

    private CourseDTO convertToDTO(Course course) {
        CourseDTO dto = new CourseDTO();
        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setCategory(course.getCategory());
        dto.setDuration(course.getDuration());
        dto.setMaxStudents(course.getMaxStudents());
        dto.setEnrolledStudents(course.getEnrolledStudents());
        
        if (course.getStatus() != null) {
            dto.setStatus(course.getStatus().toString());
        } else {
            dto.setStatus("ACTIVE"); // Default fallback
        }
        
        dto.setStartDate(course.getStartDate());
        dto.setEndDate(course.getEndDate());
        
        if (course.getInstructor() != null) {
            dto.setInstructorName(course.getInstructor().getFirstName() + " " + course.getInstructor().getLastName());
            dto.setInstructorId(course.getInstructor().getId());
        } else {
            dto.setInstructorName("Unknown");
            dto.setInstructorId(null);
        }
        
        return dto;
    }
}
