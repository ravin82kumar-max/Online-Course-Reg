import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axiosConfig';
import { AuthContext } from '../../context/AuthContext';
import './StudentDashboard.css';

const StudentDashboard = () => {
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  const { currentUser } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    if (!currentUser) {
      navigate('/login');
      return;
    }

    const fetchDashboardData = async () => {
      setLoading(true);
      try {
        const [enrollmentsRes] = await Promise.all([
          api.get(`/enrollments/student/${currentUser.userId}`)
        ]);
        
        setEnrollments(enrollmentsRes.data.data || []);
      } catch (err) {
        setError('Failed to load dashboard data. Please try again later.');
      } finally {
        setLoading(false);
      }
    };

    fetchDashboardData();
  }, [currentUser, navigate]);

  if (loading) return <div className="loading-spinner">Loading dashboard...</div>;
  if (error) return <div className="error-message">{error}</div>;

  return (
    <div className="dashboard-container">
      <div className="dashboard-header">
        <h1>Student Dashboard</h1>
        <p>Welcome back! Here's an overview of your learning journey.</p>
      </div>

      <div className="dashboard-tabs">
        <button 
          className="tab-btn active"
        >
          My Enrollments
        </button>
      </div>

      <div className="dashboard-content">
          <div className="enrollments-section">
            {enrollments.length === 0 ? (
              <div className="empty-state">
                <p>You haven't enrolled in any courses yet.</p>
                <button onClick={() => navigate('/')} className="btn-primary">Browse Courses</button>
              </div>
            ) : (
              <div className="table-responsive">
                <table className="dashboard-table">
                  <thead>
                    <tr>
                      <th>Course Name</th>
                      <th>Status</th>
                      <th>Progress</th>
                      <th>Certificate</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {enrollments.map(enrollment => (
                      <tr key={enrollment.id}>
                        <td className="font-semibold">{enrollment.courseName}</td>
                        <td>
                          <span className={`status-badge status-${enrollment.status.toLowerCase()}`}>
                            {enrollment.status}
                          </span>
                        </td>
                        <td>
                          <div className="progress-container">
                            <div 
                              className="progress-bar" 
                              style={{ width: `${enrollment.completionPercentage}%` }}
                            ></div>
                          </div>
                          <span className="progress-text">{enrollment.completionPercentage}%</span>
                        </td>
                        <td>
                          {enrollment.certificateEarned ? '🏆 Earned' : 'Not yet'}
                        </td>
                        <td>
                          <button className="btn-action">Continue</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
      </div>
    </div>
  );
};

export default StudentDashboard;
