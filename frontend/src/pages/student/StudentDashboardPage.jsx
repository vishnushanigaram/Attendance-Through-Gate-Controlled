import { useEffect, useState } from 'react';
import { Award, CheckCircle, Clock, XCircle } from 'lucide-react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatCard from '../../components/StatCard';
import StatusBadge from '../../components/StatusBadge';
import AttendanceBarChart from '../../components/AttendanceBarChart';
import LoadingSpinner from '../../components/LoadingSpinner';
import { studentPortalApi } from '../../api/studentPortalApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function StudentDashboardPage() {
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    studentPortalApi
      .getDashboard()
      .then(setDashboard)
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load student dashboard.')))
      .finally(() => setLoading(false));
  }, []);

  return (
    <DashboardLayout title="Student Attendance Dashboard">
      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <LoadingSpinner />
      ) : dashboard ? (
        <>
          <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
            <div>
              <div style={{ fontSize: '0.82rem', color: 'var(--text-light)', fontWeight: 600 }}>
                {dashboard.studentCode} • {dashboard.department} (Semester {dashboard.semester})
              </div>
              <h2 style={{ fontSize: '1.3rem', fontWeight: 800, marginTop: '0.15rem' }}>{dashboard.fullName}</h2>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                {dashboard.email} &nbsp;|&nbsp; Classes: {dashboard.enrolledClasses?.join(', ') || 'None'}
              </div>
            </div>
            <div style={{ textAlign: 'right' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-light)', marginBottom: '0.3rem', fontWeight: 600 }}>
                LIVE GATE PRESENCE
              </div>
              <StatusBadge status={dashboard.campusStatus} />
              {dashboard.lastGateActivityAt && (
                <div style={{ fontSize: '0.75rem', color: 'var(--text-light)', marginTop: '0.3rem' }}>
                  Updated {new Date(dashboard.lastGateActivityAt).toLocaleString()}
                </div>
              )}
            </div>
          </div>

          <div className="stats-grid">
            <StatCard
              label="Attendance Percentage"
              value={`${Number(dashboard.attendancePercentage || 0).toFixed(1)}%`}
              subtext="Present Hours / Total Submitted Hours"
              icon={Award}
              tone={dashboard.attendancePercentage >= 75 ? 'green' : 'amber'}
            />
            <StatCard
              label="Present Hours"
              value={dashboard.presentHours}
              subtext="Attended class hours"
              icon={CheckCircle}
              tone="green"
            />
            <StatCard
              label="Total Submitted Hours"
              value={dashboard.totalHours}
              subtext="Across all submitted sessions"
              icon={Clock}
              tone="blue"
            />
            <StatCard
              label="Absent Hours"
              value={dashboard.absentHours}
              subtext="Missed class hours"
              icon={XCircle}
              tone="red"
            />
          </div>

          <div className="grid-2">
            <div className="card">
              <div className="card-header">
                <h2 className="card-title">Subject-Wise Attendance Breakdown</h2>
              </div>
              <AttendanceBarChart subjects={dashboard.subjectSummaries} />
            </div>

            <div className="card">
              <div className="card-header">
                <h2 className="card-title">Subject Summary Table</h2>
              </div>
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Subject</th>
                      <th>Sessions</th>
                      <th>Present / Total Hrs</th>
                      <th>%</th>
                    </tr>
                  </thead>
                  <tbody>
                    {(dashboard.subjectSummaries || []).map((sub) => (
                      <tr key={sub.subjectId}>
                        <td>
                          <strong>{sub.subjectCode}</strong> — {sub.subjectName}
                        </td>
                        <td>{sub.sessionsCount}</td>
                        <td>
                          {sub.presentHours} / {sub.totalHours}
                        </td>
                        <td>
                          <span className={`badge ${sub.attendancePercentage >= 75 ? 'badge-present' : 'badge-absent'}`}>
                            {sub.attendancePercentage.toFixed(1)}%
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="card-header">
              <h2 className="card-title">Recent Class Attendance Records</h2>
            </div>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Subject</th>
                    <th>Faculty</th>
                    <th>Hours</th>
                    <th>Gate Status at Marking</th>
                    <th>Attendance</th>
                  </tr>
                </thead>
                <tbody>
                  {(dashboard.recentRecords || []).length === 0 ? (
                    <tr>
                      <td colSpan={6} style={{ textAlign: 'center', color: 'var(--text-light)' }}>
                        No attendance records yet.
                      </td>
                    </tr>
                  ) : (
                    dashboard.recentRecords.map((rec) => (
                      <tr key={rec.id}>
                        <td>{rec.sessionDate} (Slot {rec.sessionSlot})</td>
                        <td>{rec.subjectCode} — {rec.subjectName}</td>
                        <td>{rec.facultyName}</td>
                        <td>{rec.durationHours}</td>
                        <td><StatusBadge status={rec.campusStatusAtMarking} /></td>
                        <td><StatusBadge status={rec.status} /></td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </>
      ) : null}
    </DashboardLayout>
  );
}
