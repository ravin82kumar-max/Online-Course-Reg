import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { AuthContext } from '../../context/AuthContext';
import './CourseList.css';

const CourseList = () => {
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const { currentUser } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    fetchCourses();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const fetchCourses = async (keyword = '') => {
    setLoading(true);
    try {
      const endpoint = keyword ? `/courses/search?keyword=${keyword}` : '/courses/available';
      const response = await api.get(endpoint);
      setCourses(response.data.data || []);
      setError(null);
    } catch (err) {
      setError('Failed to fetch courses. Please try again later.');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    fetchCourses(searchTerm);
  };

  const handleEnroll = (course) => {
    if (!currentUser) {
      navigate('/login', { state: { message: 'Please login to enroll in a course.' } });
      return;
    }
    
    // Pass course details to payment/enrollment flow
    navigate('/enroll', { state: { course } });
  };

  return (
    <div className="course-container">
      <div className="course-header">
        <h1>Available Courses</h1>
        <p>Discover new skills and elevate your career</p>
      </div>

      <div className="search-section">
        <form onSubmit={handleSearch} className="search-form">
          <input
            type="text"
            placeholder="Search for courses..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="search-input"
          />
          <button type="submit" className="search-button">Search</button>
        </form>
      </div>

      {loading ? (
        <div className="loading-spinner">Loading courses...</div>
      ) : error ? (
        <div className="error-message">{error}</div>
      ) : courses.length === 0 ? (
        <div className="no-courses">No courses found matching your criteria.</div>
      ) : (
        <div className="course-grid">
          {courses.map(course => (
            <div key={course.id} className="course-card">
              <div className="course-card-header">
                <span className="course-category">{course.category}</span>
              </div>
              <div className="course-card-body">
                <h3>{course.title}</h3>
                <p className="course-desc">{course.description}</p>
                
                <div className="course-meta">
                  <span>👨‍🏫 {course.instructorName}</span>
                  <span>⏱️ {course.duration} hours</span>
                  <span>👥 {course.enrolledStudents}/{course.maxStudents} Enrolled</span>
                </div>
              </div>
              <div className="course-card-footer">
                <button 
                  onClick={() => handleEnroll(course)} 
                  className="btn-enroll"
                  disabled={course.enrolledStudents >= course.maxStudents}
                >
                  {course.enrolledStudents >= course.maxStudents ? 'Course Full' : 'Enroll Now'}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default CourseList;
