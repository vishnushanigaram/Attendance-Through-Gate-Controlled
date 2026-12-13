import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { AlertTriangle, CheckCircle2 } from 'lucide-react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatusBadge from '../../components/StatusBadge';
import ConfirmDialog from '../../components/ConfirmDialog';
import ToastNotification from '../../components/ToastNotification';
import LoadingSpinner from '../../components/LoadingSpinner';
import { facultyApi } from '../../api/facultyApi';
import { attendanceApi } from '../../api/attendanceApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function MarkAttendancePage() {
  const [searchParams] = useSearchParams();
  const [assignments, setAssignments] = useState([]);
  const [selectedKey, setSelectedKey] = useState('');
  const [sessionDate, setSessionDate] = useState(new Date().toISOString().slice(0, 10));
  const [sessionSlot, setSessionSlot] = useState(1);
  const [durationHours, setDurationHours] = useState('1.00');
  const [topic, setTopic] = useState('');

  const [students, setStudents] = useState([]);
  const [marks, setMarks] = useState({});
  const [loadingRoster, setLoadingRoster] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [toast, setToast] = useState(null);

  const showToast = (type, message) => {
    setToast({ type, message });
    setTimeout(() => setToast(null), 4500);
  };

  useEffect(() => {
    facultyApi
      .getAssignedClasses()
      .then((list) => {
        setAssignments(list);
        const paramClass = searchParams.get('classId');
        const paramSub = searchParams.get('subjectId');
        const matched = list.find(
          (a) => String(a.classId) === paramClass && String(a.subjectId) === paramSub
        );
        const initial = matched || list[0];
        if (initial) {
          setSelectedKey(`${initial.classId}:${initial.subjectId}`);
        }
      })
      .catch((err) => showToast('error', extractErrorMessage(err)));
  }, [searchParams]);

  const currentAssignment = assignments.find((a) => `${a.classId}:${a.subjectId}` === selectedKey);

  useEffect(() => {
    if (!currentAssignment) return;
    setLoadingRoster(true);
    facultyApi
      .getClassStudents(currentAssignment.classId)
      .then((roster) => {
        setStudents(roster);
        const initialMarks = {};
        roster.forEach((s) => {
          // Default INSIDE students to PRESENT and OUTSIDE students strictly to ABSENT
          initialMarks[s.studentId] = s.eligibleForPresent ? 'PRESENT' : 'ABSENT';
        });
        setMarks(initialMarks);
      })
      .catch((err) => showToast('error', extractErrorMessage(err)))
      .finally(() => setLoadingRoster(false));
  }, [currentAssignment?.classId]);

  const handleToggle = (student, nextStatus) => {
    if (nextStatus === 'PRESENT' && !student.eligibleForPresent) {
      return;
    }
    setMarks((prev) => ({ ...prev, [student.studentId]: nextStatus }));
  };

  const submitAttendance = async () => {
    setConfirmOpen(false);
    if (!currentAssignment) return;
    try {
      const payload = {
        classId: currentAssignment.classId,
        subjectId: currentAssignment.subjectId,
        sessionDate,
        sessionSlot: Number(sessionSlot),
        durationHours: Number(durationHours),
        topic: topic.trim() || undefined,
        records: students.map((s) => ({
          studentId: s.studentId,
          status: s.eligibleForPresent ? (marks[s.studentId] || 'ABSENT') : 'ABSENT',
        })),
      };
      await attendanceApi.submitSession(payload);
      showToast('success', `Attendance submitted for ${currentAssignment.classCode} (${currentAssignment.subjectCode}).`);
      setTopic('');
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    }
  };

  const insideCount = students.filter((s) => s.eligibleForPresent).length;
  const presentSelected = students.filter((s) => s.eligibleForPresent && marks[s.studentId] === 'PRESENT').length;

  return (
    <DashboardLayout title="Mark Classroom Attendance">
      <div className="card">
        <div className="form-row">
          <div className="form-group">
            <label className="form-label">Assigned Class & Subject</label>
            <select className="select" value={selectedKey} onChange={(e) => setSelectedKey(e.target.value)}>
              {assignments.map((a) => (
                <option key={a.id} value={`${a.classId}:${a.subjectId}`}>
                  {a.classCode} — {a.subjectCode}: {a.subjectName}
                </option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">Session Date</label>
            <input className="input" type="date" value={sessionDate} onChange={(e) => setSessionDate(e.target.value)} />
          </div>
          <div className="form-group">
            <label className="form-label">Period / Slot</label>
            <input className="input" type="number" min={1} max={10} value={sessionSlot} onChange={(e) => setSessionSlot(e.target.value)} />
          </div>
          <div className="form-group">
            <label className="form-label">Duration (Hours)</label>
            <input className="input" type="number" step="0.5" min="0.5" max="4" value={durationHours} onChange={(e) => setDurationHours(e.target.value)} />
          </div>
          <div className="form-group">
            <label className="form-label">Topic Covered</label>
            <input className="input" placeholder="e.g. Binary Search Trees" value={topic} onChange={(e) => setTopic(e.target.value)} />
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <div>
            <h2 className="card-title">Class Roster & Campus Gate Presence</h2>
            <p style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
              Inside Campus: <strong>{insideCount}/{students.length}</strong> &nbsp;|&nbsp; Marked Present:{' '}
              <strong>{presentSelected}</strong> &nbsp;|&nbsp; Students outside campus have PRESENT disabled.
            </p>
          </div>
          <button
            type="button"
            className="btn btn-primary"
            disabled={!students.length || loadingRoster}
            onClick={() => setConfirmOpen(true)}
          >
            <CheckCircle2 size={16} /> Submit Attendance Session
          </button>
        </div>

        {loadingRoster ? (
          <LoadingSpinner label="Checking live campus gate presence..." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Student ID</th>
                  <th>Name</th>
                  <th>Campus Presence</th>
                  <th>Eligibility</th>
                  <th>Attendance Decision</th>
                </tr>
              </thead>
              <tbody>
                {students.map((s) => {
                  const status = marks[s.studentId] || 'ABSENT';
                  return (
                    <tr key={s.studentId} style={{ opacity: s.eligibleForPresent ? 1 : 0.78 }}>
                      <td><strong>{s.studentCode}</strong></td>
                      <td>{s.fullName}</td>
                      <td><StatusBadge status={s.campusStatus} /></td>
                      <td>
                        {s.eligibleForPresent ? (
                          <span style={{ color: 'var(--success)', fontWeight: 600, fontSize: '0.82rem' }}>
                            Eligible
                          </span>
                        ) : (
                          <span style={{ color: 'var(--danger)', fontWeight: 600, fontSize: '0.82rem', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                            <AlertTriangle size={14} /> Outside Campus
                          </span>
                        )}
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: '0.45rem' }}>
                          <button
                            type="button"
                            className={`btn btn-sm ${status === 'PRESENT' ? 'btn-success' : 'btn-outline'}`}
                            disabled={!s.eligibleForPresent}
                            title={!s.eligibleForPresent ? 'Student must enter via security gate first' : 'Mark Present'}
                            onClick={() => handleToggle(s, 'PRESENT')}
                          >
                            PRESENT
                          </button>
                          <button
                            type="button"
                            className={`btn btn-sm ${status === 'ABSENT' ? 'btn-danger' : 'btn-outline'}`}
                            onClick={() => handleToggle(s, 'ABSENT')}
                          >
                            ABSENT
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <ConfirmDialog
        open={confirmOpen}
        title="Confirm Attendance Submission"
        message={`Submit attendance for ${currentAssignment?.classCode} (${currentAssignment?.subjectCode}) on ${sessionDate} (Slot ${sessionSlot})? ${presentSelected} present, ${students.length - presentSelected} absent.`}
        confirmLabel="Submit Session"
        tone="primary"
        onConfirm={submitAttendance}
        onCancel={() => setConfirmOpen(false)}
      />

      <ToastNotification toast={toast} onClose={() => setToast(null)} />
    </DashboardLayout>
  );
}
