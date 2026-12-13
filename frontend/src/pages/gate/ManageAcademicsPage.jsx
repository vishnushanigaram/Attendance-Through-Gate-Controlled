import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout';
import ToastNotification from '../../components/ToastNotification';
import LoadingSpinner from '../../components/LoadingSpinner';
import { academicApi } from '../../api/academicApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function ManageAcademicsPage() {
  const [faculty, setFaculty] = useState([]);
  const [classes, setClasses] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [toast, setToast] = useState(null);

  const [facForm, setFacForm] = useState({ username: '', email: '', password: '', fullName: '', facultyCode: '', department: 'Computer Science', designation: 'Assistant Professor' });
  const [clsForm, setClsForm] = useState({ classCode: '', name: '', department: 'Computer Science', semester: 1, academicYear: '2026-27' });
  const [subForm, setSubForm] = useState({ subjectCode: '', name: '', classId: '' });
  const [assignForm, setAssignForm] = useState({ facultyId: '', classId: '', subjectId: '', academicYear: '2026-27' });

  const showToast = (type, message) => {
    setToast({ type, message });
    setTimeout(() => setToast(null), 4000);
  };

  const loadAll = async () => {
    setLoading(true);
    try {
      const [f, c, s, a] = await Promise.all([
        academicApi.getFaculty(),
        academicApi.getClasses(),
        academicApi.getSubjects(),
        academicApi.getAssignments(),
      ]);
      setFaculty(f);
      setClasses(c);
      setSubjects(s);
      setAssignments(a);
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const submitForm = async (fn, successMsg, reset) => {
    try {
      await fn();
      showToast('success', successMsg);
      reset();
      await loadAll();
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    }
  };

  const filteredSubjectsForAssign = assignForm.classId
    ? subjects.filter((s) => String(s.classId) === String(assignForm.classId))
    : subjects;

  return (
    <DashboardLayout title="Faculty, Classes, Subjects & Assignments">
      {loading ? (
        <LoadingSpinner />
      ) : (
        <>
          <div className="grid-2">
            <div className="card">
              <h2 className="card-title" style={{ marginBottom: '0.85rem' }}>Add Faculty Member</h2>
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  submitForm(() => academicApi.createFaculty(facForm), 'Faculty created.', () =>
                    setFacForm({ username: '', email: '', password: '', fullName: '', facultyCode: '', department: 'Computer Science', designation: 'Assistant Professor' })
                  );
                }}
                style={{ display: 'flex', flexDirection: 'column', gap: '0.7rem' }}
              >
                <div className="form-row">
                  <input className="input" required placeholder="Faculty Code (FAC003)" value={facForm.facultyCode} onChange={(e) => setFacForm({ ...facForm, facultyCode: e.target.value })} />
                  <input className="input" required placeholder="Full Name" value={facForm.fullName} onChange={(e) => setFacForm({ ...facForm, fullName: e.target.value })} />
                </div>
                <div className="form-row">
                  <input className="input" required placeholder="Username" value={facForm.username} onChange={(e) => setFacForm({ ...facForm, username: e.target.value })} />
                  <input className="input" type="email" required placeholder="Email" value={facForm.email} onChange={(e) => setFacForm({ ...facForm, email: e.target.value })} />
                </div>
                <div className="form-row">
                  <input className="input" type="password" required minLength={6} placeholder="Password" value={facForm.password} onChange={(e) => setFacForm({ ...facForm, password: e.target.value })} />
                  <input className="input" required placeholder="Department" value={facForm.department} onChange={(e) => setFacForm({ ...facForm, department: e.target.value })} />
                </div>
                <input className="input" required placeholder="Designation" value={facForm.designation} onChange={(e) => setFacForm({ ...facForm, designation: e.target.value })} />
                <button type="submit" className="btn btn-primary">Create Faculty</button>
              </form>
            </div>

            <div className="card">
              <h2 className="card-title" style={{ marginBottom: '0.85rem' }}>Add Class & Subject</h2>
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  submitForm(() => academicApi.createClass({ ...clsForm, semester: Number(clsForm.semester) }), 'Class created.', () =>
                    setClsForm({ classCode: '', name: '', department: 'Computer Science', semester: 1, academicYear: '2026-27' })
                  );
                }}
                style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem', marginBottom: '1rem' }}
              >
                <div className="form-row">
                  <input className="input" required placeholder="Class Code (CSE-4A)" value={clsForm.classCode} onChange={(e) => setClsForm({ ...clsForm, classCode: e.target.value })} />
                  <input className="input" required placeholder="Class Name" value={clsForm.name} onChange={(e) => setClsForm({ ...clsForm, name: e.target.value })} />
                </div>
                <div className="form-row">
                  <input className="input" required placeholder="Department" value={clsForm.department} onChange={(e) => setClsForm({ ...clsForm, department: e.target.value })} />
                  <input className="input" type="number" min={1} required value={clsForm.semester} onChange={(e) => setClsForm({ ...clsForm, semester: e.target.value })} />
                  <input className="input" required placeholder="Academic Year" value={clsForm.academicYear} onChange={(e) => setClsForm({ ...clsForm, academicYear: e.target.value })} />
                </div>
                <button type="submit" className="btn btn-outline">Create Class</button>
              </form>

              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  submitForm(() => academicApi.createSubject({ ...subForm, classId: Number(subForm.classId) }), 'Subject created.', () =>
                    setSubForm({ subjectCode: '', name: '', classId: '' })
                  );
                }}
                style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem', borderTop: '1px solid var(--border)', paddingTop: '1rem' }}
              >
                <div className="form-row">
                  <input className="input" required placeholder="Subject Code (CS401)" value={subForm.subjectCode} onChange={(e) => setSubForm({ ...subForm, subjectCode: e.target.value })} />
                  <input className="input" required placeholder="Subject Name" value={subForm.name} onChange={(e) => setSubForm({ ...subForm, name: e.target.value })} />
                </div>
                <select className="select" required value={subForm.classId} onChange={(e) => setSubForm({ ...subForm, classId: e.target.value })}>
                  <option value="">-- Select Class --</option>
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>{c.classCode} — {c.name}</option>
                  ))}
                </select>
                <button type="submit" className="btn btn-outline">Create Subject</button>
              </form>
            </div>
          </div>

          <div className="card">
            <h2 className="card-title" style={{ marginBottom: '0.85rem' }}>Assign Faculty to Class & Subject</h2>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                submitForm(
                  () => academicApi.createAssignment({
                    facultyId: Number(assignForm.facultyId),
                    classId: Number(assignForm.classId),
                    subjectId: Number(assignForm.subjectId),
                    academicYear: assignForm.academicYear,
                  }),
                  'Faculty assigned successfully.',
                  () => setAssignForm({ facultyId: '', classId: '', subjectId: '', academicYear: '2026-27' })
                );
              }}
              className="form-row"
              style={{ alignItems: 'end', marginBottom: '1rem' }}
            >
              <div className="form-group">
                <label className="form-label">Faculty</label>
                <select className="select" required value={assignForm.facultyId} onChange={(e) => setAssignForm({ ...assignForm, facultyId: e.target.value })}>
                  <option value="">-- Select Faculty --</option>
                  {faculty.map((f) => (
                    <option key={f.id} value={f.id}>{f.facultyCode} — {f.fullName}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Class</label>
                <select className="select" required value={assignForm.classId} onChange={(e) => setAssignForm({ ...assignForm, classId: e.target.value, subjectId: '' })}>
                  <option value="">-- Select Class --</option>
                  {classes.map((c) => (
                    <option key={c.id} value={c.id}>{c.classCode} — {c.name}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Subject</label>
                <select className="select" required value={assignForm.subjectId} onChange={(e) => setAssignForm({ ...assignForm, subjectId: e.target.value })}>
                  <option value="">-- Select Subject --</option>
                  {filteredSubjectsForAssign.map((s) => (
                    <option key={s.id} value={s.id}>{s.subjectCode} — {s.name}</option>
                  ))}
                </select>
              </div>
              <button type="submit" className="btn btn-primary">Assign Faculty</button>
            </form>

            <div className="table-wrap">
              <table className="table">
                <thead>
                  <tr>
                    <th>Faculty</th>
                    <th>Class</th>
                    <th>Subject</th>
                    <th>Academic Year</th>
                  </tr>
                </thead>
                <tbody>
                  {assignments.map((a) => (
                    <tr key={a.id}>
                      <td>{a.facultyCode} — {a.facultyName}</td>
                      <td>{a.classCode} ({a.className})</td>
                      <td>{a.subjectCode} — {a.subjectName}</td>
                      <td>{a.academicYear}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
      <ToastNotification toast={toast} onClose={() => setToast(null)} />
    </DashboardLayout>
  );
}
