import { useEffect, useState } from 'react';
import { Calendar, ClipboardList, DoorOpen, Users } from 'lucide-react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatCard from '../../components/StatCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import { academicApi } from '../../api/academicApi';
import { reportApi } from '../../api/studentPortalApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function AdminReportsPage() {
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [daily, setDaily] = useState(null);
  const [classes, setClasses] = useState([]);
  const [selectedClassId, setSelectedClassId] = useState('');
  const [classReport, setClassReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([reportApi.getDailyReport(date), academicApi.getClasses()])
      .then(([d, cls]) => {
        setDaily(d);
        setClasses(cls);
        if (cls.length && !selectedClassId) {
          setSelectedClassId(String(cls[0].id));
        }
      })
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [date]);

  useEffect(() => {
    if (!selectedClassId) return;
    reportApi
      .getClassReport(selectedClassId)
      .then(setClassReport)
      .catch((err) => setError(extractErrorMessage(err)));
  }, [selectedClassId]);

  return (
    <DashboardLayout title="Campus & Attendance Reports">
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Daily Campus Activity Report</h2>
          <input className="input" style={{ maxWidth: '180px' }} type="date" value={date} onChange={(e) => setDate(e.target.value)} />
        </div>

        {loading ? (
          <LoadingSpinner />
        ) : (
          <div className="stats-grid">
            <StatCard label="Total Students" value={daily?.totalStudents ?? 0} icon={Users} tone="blue" />
            <StatCard label="Currently Inside" value={daily?.currentlyInsideCount ?? 0} icon={DoorOpen} tone="green" />
            <StatCard label="Gate Entries / Exits" value={`${daily?.entriesCount ?? 0} / ${daily?.exitsCount ?? 0}`} icon={Calendar} tone="amber" />
            <StatCard label="Attendance Sessions" value={daily?.attendanceSessionsCount ?? 0} icon={ClipboardList} tone="blue" />
          </div>
        )}
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Class-Wise Attendance Report</h2>
          <select className="select" style={{ maxWidth: '300px' }} value={selectedClassId} onChange={(e) => setSelectedClassId(e.target.value)}>
            {classes.map((c) => (
              <option key={c.id} value={c.id}>{c.classCode} — {c.name}</option>
            ))}
          </select>
        </div>

        {classReport && (
          <>
            <p style={{ fontSize: '0.88rem', color: 'var(--text-muted)', marginBottom: '0.9rem' }}>
              Submitted Sessions: <strong>{classReport.totalSessions}</strong> &nbsp;|&nbsp; Class Average Attendance:{' '}
              <strong>{classReport.averageAttendancePercentage}%</strong>
            </p>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Student ID</th>
                    <th>Student Name</th>
                    <th>Total Hours</th>
                    <th>Present Hours</th>
                    <th>Absent Hours</th>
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
    </DashboardLayout>
  );
}
