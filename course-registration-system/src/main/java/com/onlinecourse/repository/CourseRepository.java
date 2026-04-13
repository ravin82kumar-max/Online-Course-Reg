package com.onlinecourse.repository;

import com.onlinecourse.entity.Course;
import com.onlinecourse.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByCategory(String category);
    List<Course> findByInstructor(User instructor);
    List<Course> findByStatus(Course.CourseStatus status);
    
    @Query("SELECT c FROM Course c WHERE c.title LIKE %:keyword% OR c.description LIKE %:keyword%")
    List<Course> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Course c WHERE (c.status = 'ACTIVE' OR c.status IS NULL) AND (c.enrolledStudents IS NULL OR c.maxStudents IS NULL OR c.enrolledStudents < c.maxStudents)")
    List<Course> findAvailableCourses();
}
