import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BookOpen, ClipboardCheck } from 'lucide-react';
import DashboardLayout from '../../layouts/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { facultyApi } from '../../api/facultyApi';
import { reportApi } from '../../api/studentPortalApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function FacultyDashboardPage() {
  const [assignments, setAssignments] = useState([]);
  const [selectedClassId, setSelectedClassId] = useState('');
  const [classReport, setClassReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    facultyApi
      .getAssignedClasses()
      .then((data) => {
        setAssignments(data);
        if (data.length) {
          setSelectedClassId(String(data[0].classId));
        }
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (!selectedClassId) return;
    reportApi
      .getClassReport(selectedClassId)
      .then(setClassReport)
      .catch((err) => setError(extractErrorMessage(err)));
  }, [selectedClassId]);

  const uniqueClasses = Array.from(
    new Map(assignments.map((a) => [a.classId, { id: a.classId, code: a.classCode, name: a.className }])).values()
  );

  return (
    <DashboardLayout title="Faculty Dashboard">
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">My Assigned Classes & Subjects</h2>
          <Link to="/faculty/mark-attendance" className="btn btn-primary btn-sm">
            <ClipboardCheck size={15} /> Mark Attendance
          </Link>
        </div>

        {loading ? (
          <LoadingSpinner />
        ) : assignments.length === 0 ? (
          <p style={{ color: 'var(--text-muted)' }}>No classes have been assigned to your account yet.</p>
        ) : (
          <div className="stats-grid">
            {assignments.map((a) => (
              <div key={a.id} className="card" style={{ background: 'var(--surface-muted)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.4rem' }}>
                  <span className="badge badge-info">{a.classCode}</span>
                  <BookOpen size={16} color="var(--primary)" />
                </div>
                <div style={{ fontWeight: 700, fontSize: '1rem' }}>
                  {a.subjectCode} — {a.subjectName}
                </div>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginTop: '0.2rem' }}>
                  {a.className} • Sem {a.semester}
                </div>
                <div style={{ marginTop: '0.8rem' }}>
                  <Link
                    to={`/faculty/mark-attendance?classId=${a.classId}&subjectId=${a.subjectId}`}
                    className="btn btn-outline btn-sm"
                  >
                    Take Attendance
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {uniqueClasses.length > 0 && (
        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Class Attendance Statistics</h2>
            <select className="select" style={{ maxWidth: '280px' }} value={selectedClassId} onChange={(e) => setSelectedClassId(e.target.value)}>
              {uniqueClasses.map((c) => (
                <option key={c.id} value={c.id}>{c.code} — {c.name}</option>
              ))}
            </select>
          </div>

          {classReport && (
            <>
              <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)', marginBottom: '0.85rem' }}>
                Total Sessions: <strong>{classReport.totalSessions}</strong> | Class Average:{' '}
                <strong>{classReport.averageAttendancePercentage}%</strong>
              </p>
              <div className="table-wrap">
                <table className="table">
                  <thead>
                    <tr>
                      <th>Student ID</th>
                      <th>Name</th>
                      <th>Total Hrs</th>
                      <th>Present Hrs</th>
                      <th>Absent Hrs</th>
                      <th>Attendance %</th>
                    </tr>
                  </thead>
                  <tbody>
                    {classReport.studentSummaries.map((row) => (
                      <tr key={row.studentId}>
                        <td><strong>{row.studentCode}</strong></td>
                        <td>{row.studentName}</td>
                        <td>{row.totalHours}</td>
                        <td>{row.presentHours}</td>
                        <td>{row.absentHours}</td>
                        <td>
                          <span className={`badge ${row.attendancePercentage >= 75 ? 'badge-present' : 'badge-absent'}`}>
                            {row.attendancePercentage.toFixed(1)}%
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          )}
        </div>
      )}
    </DashboardLayout>
  );
}
