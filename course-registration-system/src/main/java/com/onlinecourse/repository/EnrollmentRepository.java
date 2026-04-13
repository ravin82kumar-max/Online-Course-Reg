package com.onlinecourse.repository;

import com.onlinecourse.entity.Enrollment;
import com.onlinecourse.entity.User;
import com.onlinecourse.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentAndCourse(User student, Course course);
    List<Enrollment> findByStudent(User student);
    List<Enrollment> findByCourse(Course course);
    List<Enrollment> findByStatus(Enrollment.EnrollmentStatus status);
    boolean existsByStudentAndCourse(User student, Course course);
    int countByCourse(Course course);
}
