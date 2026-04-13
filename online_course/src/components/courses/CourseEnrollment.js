import React, { useState, useContext } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { AuthContext } from '../../context/AuthContext';
import './CourseEnrollment.css';
const CourseEnrollment = () => {
  const { state } = useLocation();
  const { currentUser } = useContext(AuthContext);
  const navigate = useNavigate();
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [step, setStep] = useState(1); // 1: Confirmation, 2: Success

  // Redirect if no course data was passed
  React.useEffect(() => {
    if (!state || !state.course) {
      navigate('/');
    }
  }, [state, navigate]);

  if (!state || !state.course) {
    return null;
  }

  const { course } = state;

  const handleEnroll = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      // Enroll the student
      await api.post(`/enrollments/enroll?studentId=${currentUser.userId}&courseId=${course.id}`);
      setStep(2); // Move to success step
    } catch (err) {
       setError(err.response?.data?.message || 'Enrollment failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="enrollment-container">
      <div className="enrollment-card">
        {step === 1 && (
          <div className="enrollment-step">
            <h2>Enrollment Confirmation</h2>
            <div className="course-summary">
              <h3>{course.title}</h3>
              <p className="instructor">Instructor: {course.instructorName}</p>
              <div className="course-details">
                <span>Duration: {course.duration} hours</span>
                <span>Category: {course.category}</span>
              </div>
              <div className="price-tag">
                <span>Cost:</span>
                <span className="amount free-badge">Free</span>
              </div>
            </div>
            
            {error && <div className="error-message">{error}</div>}

            <div className="action-buttons">
              <button className="btn-secondary" onClick={() => navigate('/')} disabled={loading}>Cancel</button>
              <button className="btn-primary" onClick={handleEnroll} disabled={loading}>
                {loading ? 'Processing...' : 'Confirm Enrollment'}
              </button>
            </div>
          </div>
        )}

        {step === 2 && (
          <div className="enrollment-step success-step">
            <div className="success-icon">✅</div>
            <h2>Enrollment Successful!</h2>
            <p>You have successfully enrolled in <strong>{course.title}</strong>.</p>
            <button className="btn-primary mt-4" onClick={() => navigate('/dashboard')}>
              Go to My Dashboard
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

export default CourseEnrollment;
