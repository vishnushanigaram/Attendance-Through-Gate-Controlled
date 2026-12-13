import { useCallback, useEffect, useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatusBadge from '../../components/StatusBadge';
import ConfirmDialog from '../../components/ConfirmDialog';
import ToastNotification from '../../components/ToastNotification';
import LoadingSpinner from '../../components/LoadingSpinner';
import { studentApi } from '../../api/studentApi';
import { academicApi } from '../../api/academicApi';
import { extractErrorMessage } from '../../api/axiosClient';

const EMPTY_FORM = {
  username: '',
  email: '',
  password: '',
  fullName: '',
  studentCode: '',
  department: 'Computer Science',
  semester: 1,
  phone: '',
  classId: '',
};

export default function ManageStudentsPage() {
  const [students, setStudents] = useState([]);
  const [classes, setClasses] = useState([]);
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [toast, setToast] = useState(null);

  const showToast = (type, message) => {
    setToast({ type, message });
    setTimeout(() => setToast(null), 4000);
  };

  const loadStudents = useCallback(async () => {
    setLoading(true);
    try {
      const [studRes, classRes] = await Promise.all([
        studentApi.list({ query: query || undefined, size: 50 }),
        academicApi.getClasses(),
      ]);
      setStudents(studRes.content || []);
      setClasses(classRes || []);
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [query]);

  useEffect(() => {
    loadStudents();
  }, [loadStudents]);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await studentApi.create({
        ...form,
        semester: Number(form.semester),
        classId: form.classId ? Number(form.classId) : null,
      });
      showToast('success', `Student ${form.studentCode.toUpperCase()} created.`);
      setForm(EMPTY_FORM);
      setShowForm(false);
      await loadStudents();
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await studentApi.remove(deleteTarget.id);
      showToast('success', `Student ${deleteTarget.studentCode} deactivated.`);
      setDeleteTarget(null);
      await loadStudents();
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout title="Manage Students">
      <div className="card">
        <div className="card-header">
          <input
            className="input"
            style={{ maxWidth: '300px' }}
            placeholder="Search by ID, name, or email..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          <button type="button" className="btn btn-primary" onClick={() => setShowForm((s) => !s)}>
            <Plus size={16} /> {showForm ? 'Close Form' : 'Register Student'}
          </button>
        </div>

        {showForm && (
          <form onSubmit={handleCreate} style={{ marginBottom: '1.25rem', padding: '1rem', background: 'var(--surface-muted)', borderRadius: '8px' }}>
            <div className="form-row">
              <div className="form-group">
                <label className="form-label">Student ID Code</label>
                <input className="input" required value={form.studentCode} onChange={(e) => setForm({ ...form, studentCode: e.target.value })} placeholder="STU2026006" />
              </div>
              <div className="form-group">
                <label className="form-label">Full Name</label>
                <input className="input" required value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Username</label>
                <input className="input" required value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Email</label>
                <input className="input" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Initial Password</label>
                <input className="input" type="password" required minLength={6} value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Department</label>
                <input className="input" required value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Semester</label>
                <input className="input" type="number" min={1} max={8} required value={form.semester} onChange={(e) => setForm({ ...form, semester: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Enroll Class</label>
                <select className="select" value={form.classId} onChange={(e) => setForm({ ...form, classId: e.target.value })}>
                  <option value="">-- Select Class --</option>
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.classCode} — {c.name}
                    </option>
                  ))}
                </select>
              </div>
            </div>
            <div style={{ marginTop: '0.9rem', display: 'flex', justifyContent: 'flex-end' }}>
              <button type="submit" className="btn btn-success">Save Student</button>
            </div>
          </form>
        )}

        {loading ? (
          <LoadingSpinner />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Student ID</th>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Department / Sem</th>
                  <th>Enrolled Classes</th>
                  <th>Campus Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {students.map((s) => (
                  <tr key={s.id}>
                    <td><strong>{s.studentCode}</strong></td>
                    <td>{s.fullName}</td>
                    <td>{s.email}</td>
                    <td>{s.department} (Sem {s.semester})</td>
                    <td>{s.enrolledClasses?.join(', ') || 'Unassigned'}</td>
                    <td><StatusBadge status={s.campusStatus} /></td>
                    <td>
                      <button type="button" className="btn btn-danger btn-sm" onClick={() => setDeleteTarget(s)}>
                        <Trash2 size={14} /> Deactivate
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Deactivate Student"
        message={`Deactivate ${deleteTarget?.fullName} (${deleteTarget?.studentCode})? Historical logs and attendance records will be preserved.`}
        confirmLabel="Deactivate"
        tone="danger"
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />

      <ToastNotification toast={toast} onClose={() => setToast(null)} />
    </DashboardLayout>
  );
}
