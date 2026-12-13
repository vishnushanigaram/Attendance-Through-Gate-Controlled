import { useCallback, useEffect, useState } from 'react';
import { DoorClosed, DoorOpen, LogIn, LogOut, Search, Users } from 'lucide-react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatCard from '../../components/StatCard';
import StatusBadge from '../../components/StatusBadge';
import ConfirmDialog from '../../components/ConfirmDialog';
import ToastNotification from '../../components/ToastNotification';
import LoadingSpinner from '../../components/LoadingSpinner';
import { gateApi } from '../../api/gateApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function GateDashboardPage() {
  const [stats, setStats] = useState(null);
  const [tab, setTab] = useState('INSIDE'); // INSIDE | OUTSIDE
  const [students, setStudents] = useState([]);
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const [studentCodeInput, setStudentCodeInput] = useState('');
  const [remarks, setRemarks] = useState('');
  const [confirmState, setConfirmState] = useState({ open: false, action: null, studentCode: '' });
  const [toast, setToast] = useState(null);

  const showToast = (type, message) => {
    setToast({ type, message });
    setTimeout(() => setToast(null), 4000);
  };

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [statsRes, listRes] = await Promise.all([
        gateApi.getDailyStats(),
        tab === 'INSIDE'
          ? gateApi.getPresentStudents({ query, page, size: 12 })
          : gateApi.getExitedStudents({ query, page, size: 12 }),
      ]);
      setStats(statsRes);
      setStudents(listRes.content || []);
      setTotalPages(listRes.totalPages || 0);
    } catch (err) {
      showToast('error', extractErrorMessage(err, 'Failed to load gate dashboard.'));
    } finally {
      setLoading(false);
    }
  }, [tab, query, page]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const openActionConfirm = (action, code) => {
    const cleanCode = (code || '').trim().toUpperCase();
    if (!cleanCode) {
      showToast('error', 'Please enter a valid Student ID code.');
      return;
    }
    setConfirmState({ open: true, action, studentCode: cleanCode });
  };

  const executeGateAction = async () => {
    const { action, studentCode } = confirmState;
    setConfirmState({ open: false, action: null, studentCode: '' });
    try {
      const payload = { studentCode, remarks: remarks.trim() || undefined };
      if (action === 'ENTRY') {
        await gateApi.recordEntry(payload);
        showToast('success', `Campus ENTRY recorded for ${studentCode}.`);
      } else {
        await gateApi.recordExit(payload);
        showToast('success', `Campus EXIT recorded for ${studentCode}.`);
      }
      setStudentCodeInput('');
      setRemarks('');
      await loadData();
    } catch (err) {
      showToast('error', extractErrorMessage(err));
    }
  };

  return (
    <DashboardLayout title="Gate Security Control">
      <div className="stats-grid">
        <StatCard
          label="Registered Students"
          value={stats?.totalRegisteredStudents ?? '-'}
          icon={Users}
          tone="blue"
        />
        <StatCard
          label="Currently Inside Campus"
          value={stats?.currentlyInsideCount ?? '-'}
          subtext={`Entries today: ${stats?.entriesOnDate ?? 0}`}
          icon={DoorOpen}
          tone="green"
        />
        <StatCard
          label="Currently Outside"
          value={stats?.currentlyOutsideCount ?? '-'}
          subtext={`Exits today: ${stats?.exitsOnDate ?? 0}`}
          icon={DoorClosed}
          tone="red"
        />
      </div>

      <div className="card">
        <div className="card-header">
          <h2 className="card-title">Register Campus Entry / Exit by Student ID</h2>
        </div>
        <div className="form-row" style={{ alignItems: 'end' }}>
          <div className="form-group">
            <label className="form-label" htmlFor="gateStudentCode">
              Student ID Code
            </label>
            <input
              id="gateStudentCode"
              className="input"
              placeholder="e.g. STU2026003"
              value={studentCodeInput}
              onChange={(e) => setStudentCodeInput(e.target.value)}
            />
          </div>
          <div className="form-group">
            <label className="form-label" htmlFor="gateRemarks">
              Remarks (Optional)
            </label>
            <input
              id="gateRemarks"
              className="input"
              placeholder="Main Gate / Late pass note"
              value={remarks}
              onChange={(e) => setRemarks(e.target.value)}
            />
          </div>
          <div style={{ display: 'flex', gap: '0.6rem' }}>
            <button
              type="button"
              className="btn btn-success"
              onClick={() => openActionConfirm('ENTRY', studentCodeInput)}
            >
              <LogIn size={16} /> Register Entry
            </button>
            <button
              type="button"
              className="btn btn-danger"
              onClick={() => openActionConfirm('EXIT', studentCodeInput)}
            >
              <LogOut size={16} /> Register Exit
            </button>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              type="button"
              className={`btn btn-sm ${tab === 'INSIDE' ? 'btn-primary' : 'btn-outline'}`}
              onClick={() => {
                setTab('INSIDE');
                setPage(0);
              }}
            >
              Currently Inside ({stats?.currentlyInsideCount ?? 0})
            </button>
            <button
              type="button"
              className={`btn btn-sm ${tab === 'OUTSIDE' ? 'btn-primary' : 'btn-outline'}`}
              onClick={() => {
                setTab('OUTSIDE');
                setPage(0);
              }}
            >
              Outside / Exited ({stats?.currentlyOutsideCount ?? 0})
            </button>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', minWidth: '250px' }}>
            <Search size={16} color="var(--text-light)" />
            <input
              className="input"
              placeholder="Search student ID, name, email..."
              value={query}
              onChange={(e) => {
                setQuery(e.target.value);
                setPage(0);
              }}
            />
          </div>
        </div>

        {loading ? (
          <LoadingSpinner label="Loading campus presence list..." />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Student ID</th>
                  <th>Name</th>
                  <th>Department / Sem</th>
                  <th>Status</th>
                  <th>Last Gate Activity</th>
                  <th>Quick Action</th>
                </tr>
              </thead>
              <tbody>
                {students.length === 0 ? (
                  <tr>
                    <td colSpan={6} style={{ textAlign: 'center', color: 'var(--text-light)' }}>
                      No matching students found.
                    </td>
                  </tr>
                ) : (
                  students.map((s) => (
                    <tr key={s.id}>
                      <td><strong>{s.studentCode}</strong></td>
                      <td>{s.fullName}</td>
                      <td>{s.department} (Sem {s.semester})</td>
                      <td><StatusBadge status={s.campusStatus} /></td>
                      <td>{s.lastGateActivityAt ? new Date(s.lastGateActivityAt).toLocaleString() : '—'}</td>
                      <td>
                        {s.campusStatus === 'OUTSIDE' ? (
                          <button
                            type="button"
                            className="btn btn-success btn-sm"
                            onClick={() => openActionConfirm('ENTRY', s.studentCode)}
                          >
                            <LogIn size={14} /> Check In
                          </button>
                        ) : (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            onClick={() => openActionConfirm('EXIT', s.studentCode)}
                          >
                            <LogOut size={14} /> Check Out
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}

        {totalPages > 1 && (
          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1rem' }}>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              disabled={page === 0}
              onClick={() => setPage((p) => p - 1)}
            >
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

      <ConfirmDialog
        open={confirmState.open}
        title={confirmState.action === 'ENTRY' ? 'Confirm Campus Entry' : 'Confirm Campus Exit'}
        message={`Proceed to register campus ${confirmState.action} for student ID ${confirmState.studentCode}?`}
        confirmLabel={confirmState.action === 'ENTRY' ? 'Confirm Entry' : 'Confirm Exit'}
        tone={confirmState.action === 'ENTRY' ? 'success' : 'danger'}
        onConfirm={executeGateAction}
        onCancel={() => setConfirmState({ open: false, action: null, studentCode: '' })}
      />

      <ToastNotification toast={toast} onClose={() => setToast(null)} />
    </DashboardLayout>
  );
}
