import { useCallback, useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import { studentPortalApi } from '../../api/studentPortalApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function StudentHistoryPage() {
  const [records, setRecords] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [subjectId, setSubjectId] = useState('');
  const [fromDate, setFromDate] = useState('');
  const [toDate, setToDate] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    studentPortalApi.getSummary().then(setSubjects).catch(() => {});
  }, []);

  const loadHistory = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await studentPortalApi.getHistory({
        subjectId: subjectId || undefined,
        fromDate: fromDate || undefined,
        toDate: toDate || undefined,
        page,
        size: 15,
      });
      setRecords(res.content || []);
      setTotalPages(res.totalPages || 0);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [subjectId, fromDate, toDate, page]);

  useEffect(() => {
    loadHistory();
  }, [loadHistory]);

  return (
    <DashboardLayout title="My Daily Attendance History">
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <div className="form-row" style={{ marginBottom: '1rem' }}>
          <div className="form-group">
            <label className="form-label">Subject</label>
            <select
              className="select"
              value={subjectId}
              onChange={(e) => {
                setSubjectId(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Subjects</option>
              {subjects.map((s) => (
                <option key={s.subjectId} value={s.subjectId}>
                  {s.subjectCode} — {s.subjectName}
                </option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">From Date</label>
            <input
              className="input"
              type="date"
              value={fromDate}
              onChange={(e) => {
                setFromDate(e.target.value);
                setPage(0);
              }}
            />
          </div>
          <div className="form-group">
            <label className="form-label">To Date</label>
            <input
              className="input"
              type="date"
              value={toDate}
              onChange={(e) => {
                setToDate(e.target.value);
                setPage(0);
              }}
            />
          </div>
        </div>

        {loading ? (
          <LoadingSpinner />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Date & Slot</th>
                  <th>Class / Subject</th>
                  <th>Faculty</th>
                  <th>Topic</th>
                  <th>Hours</th>
                  <th>Gate Status</th>
                  <th>Attendance</th>
                </tr>
              </thead>
              <tbody>
                {records.length === 0 ? (
                  <tr>
                    <td colSpan={7} style={{ textAlign: 'center', color: 'var(--text-light)' }}>
                      No attendance records match your filters.
                    </td>
                  </tr>
                ) : (
                  records.map((r) => (
                    <tr key={r.id}>
                      <td><strong>{r.sessionDate}</strong> (Slot {r.sessionSlot})</td>
                      <td>{r.classCode} • {r.subjectCode} — {r.subjectName}</td>
                      <td>{r.facultyName}</td>
                      <td>{r.topic || '—'}</td>
                      <td>{r.durationHours}</td>
                      <td><StatusBadge status={r.campusStatusAtMarking} /></td>
                      <td><StatusBadge status={r.status} /></td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}

        {totalPages > 1 && (
          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1rem' }}>
            <button type="button" className="btn btn-outline btn-sm" disabled={page === 0} onClick={() => setPage((p) => p - 1)}>
              Previous
            </button>
            <span style={{ alignSelf: 'center', fontSize: '0.85rem' }}>
              Page {page + 1} of {totalPages}
            </span>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((p) => p + 1)}
            >
              Next
            </button>
          </div>
        )}
      </div>
    </DashboardLayout>
  );
}
