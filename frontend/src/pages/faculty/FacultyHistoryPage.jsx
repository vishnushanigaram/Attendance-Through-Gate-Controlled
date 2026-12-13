import { useCallback, useEffect, useState } from 'react';
import { Edit3, Eye } from 'lucide-react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatusBadge from '../../components/StatusBadge';
import ToastNotification from '../../components/ToastNotification';
import LoadingSpinner from '../../components/LoadingSpinner';
import { attendanceApi } from '../../api/attendanceApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function FacultyHistoryPage() {
  const [sessions, setSessions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedSession, setSelectedSession] = useState(null);
  const [correctionMode, setCorrectionMode] = useState(false);
  const [correctionReason, setCorrectionReason] = useState('');
  const [editedMarks, setEditedMarks] = useState({});
  const [toast, setToast] = useState(null);

  const showToast = (type, message) => {
    setToast({ type, message });
    setTimeout(() => setToast(null), 4000);
  };

  const loadSessions = useCallback(async () => {
    setLoading(true);
    try {
      const res = await attendanceApi.getSessions({ size: 30 });
      setSessions(res.content || []);
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadSessions();
  }, [loadSessions]);

  const openSession = (sess, withEdit) => {
    setSelectedSession(sess);
    setCorrectionMode(withEdit);
    setCorrectionReason('');
    const map = {};
    (sess.records || []).forEach((r) => {
      map[r.studentId] = r.status;
    });
    setEditedMarks(map);
  };

  const saveCorrection = async (e) => {
    e.preventDefault();
    if (!selectedSession) return;
    try {
      const updated = await attendanceApi.correctSession(selectedSession.id, {
        correctionReason,
        records: selectedSession.records.map((r) => ({
          studentId: r.studentId,
          status: editedMarks[r.studentId] || r.status,
        })),
      });
      setSelectedSession(updated);
      setCorrectionMode(false);
      showToast('success', 'Attendance session corrected and logged.');
      await loadSessions();
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout title="Submitted Attendance Sessions">
      <div className="card">
        {loading ? (
          <LoadingSpinner />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Date & Slot</th>
                  <th>Class / Subject</th>
                  <th>Duration</th>
                  <th>Present / Absent</th>
                  <th>Topic</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {sessions.length === 0 ? (
                  <tr>
                    <td colSpan={6} style={{ textAlign: 'center', color: 'var(--text-light)' }}>
                      No attendance sessions submitted yet.
                    </td>
                  </tr>
                ) : (
                  sessions.map((sess) => (
                    <tr key={sess.id}>
                      <td>
                        <strong>{sess.sessionDate}</strong> (Slot {sess.sessionSlot})
                      </td>
                      <td>
                        {sess.classCode} — {sess.subjectCode} ({sess.subjectName})
                      </td>
                      <td>{sess.durationHours} hr(s)</td>
                      <td>
                        <span className="badge badge-present">{sess.presentCount} P</span>{' '}
                        <span className="badge badge-absent">{sess.absentCount} A</span>
                      </td>
                      <td>{sess.topic || '—'}</td>
                      <td style={{ display: 'flex', gap: '0.4rem' }}>
                        <button type="button" className="btn btn-outline btn-sm" onClick={() => openSession(sess, false)}>
                          <Eye size={14} /> View
                        </button>
                        <button type="button" className="btn btn-primary btn-sm" onClick={() => openSession(sess, true)}>
                          <Edit3 size={14} /> Correct
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {selectedSession && (
        <div className="card">
          <div className="card-header">
            <div>
              <h2 className="card-title">
                {selectedSession.classCode} • {selectedSession.subjectName} ({selectedSession.sessionDate}, Slot {selectedSession.sessionSlot})
              </h2>
              {selectedSession.correctionReason && (
                <p style={{ fontSize: '0.8rem', color: 'var(--warning)' }}>
                  Last Correction ({selectedSession.lastCorrectedByName}): {selectedSession.correctionReason}
                </p>
              )}
            </div>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => setSelectedSession(null)}>
              Close
            </button>
          </div>

          <form onSubmit={saveCorrection}>
            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Student ID</th>
                    <th>Student Name</th>
                    <th>Gate Presence at Marking</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {(selectedSession.records || []).map((r) => (
                    <tr key={r.id}>
                      <td><strong>{r.studentCode}</strong></td>
                      <td>{r.studentName}</td>
                      <td><StatusBadge status={r.campusStatusAtMarking} /></td>
                      <td>
                        {correctionMode ? (
                          <select
                            className="select"
                            style={{ maxWidth: '150px' }}
                            value={editedMarks[r.studentId] || r.status}
                            onChange={(e) => setEditedMarks((prev) => ({ ...prev, [r.studentId]: e.target.value }))}
                          >
                            <option value="PRESENT">PRESENT</option>
                            <option value="ABSENT">ABSENT</option>
                          </select>
                        ) : (
                          <StatusBadge status={r.status} />
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {correctionMode && (
              <div style={{ marginTop: '1rem', display: 'flex', gap: '0.75rem', alignItems: 'end', flexWrap: 'wrap' }}>
                <div className="form-group" style={{ flex: 1, minWidth: '240px' }}>
                  <label className="form-label">Correction Reason (Required for Audit)</label>
                  <input
                    className="input"
                    required
                    placeholder="e.g. Student arrived at class late after gate check-in"
                    value={correctionReason}
                    onChange={(e) => setCorrectionReason(e.target.value)}
                  />
                </div>
                <button type="submit" className="btn btn-primary">Save Correction</button>
              </div>
            )}
          </form>
        </div>
      )}

      <ToastNotification toast={toast} onClose={() => setToast(null)} />
    </DashboardLayout>
  );
}
