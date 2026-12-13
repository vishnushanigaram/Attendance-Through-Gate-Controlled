import { useCallback, useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout';
import StatusBadge from '../../components/StatusBadge';
import LoadingSpinner from '../../components/LoadingSpinner';
import { gateApi } from '../../api/gateApi';
import { extractErrorMessage } from '../../api/axiosClient';

export default function GateHistoryPage() {
  const [logs, setLogs] = useState([]);
  const [query, setQuery] = useState('');
  const [date, setDate] = useState('');
  const [openOnly, setOpenOnly] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadHistory = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const res = await gateApi.getHistory({
        query: query || undefined,
        date: date || undefined,
        openOnly,
        page,
        size: 15,
      });
      setLogs(res.content || []);
      setTotalPages(res.totalPages || 0);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load gate history.'));
    } finally {
      setLoading(false);
    }
  }, [query, date, openOnly, page]);

  useEffect(() => {
    loadHistory();
  }, [loadHistory]);

  return (
    <DashboardLayout title="Campus Gate Entry / Exit History">
      {error && <div className="alert alert-error">{error}</div>}

      <div className="card">
        <div className="form-row" style={{ marginBottom: '1rem', alignItems: 'end' }}>
          <div className="form-group">
            <label className="form-label">Search Student</label>
            <input
              className="input"
              placeholder="Student ID or name..."
              value={query}
              onChange={(e) => {
                setQuery(e.target.value);
                setPage(0);
              }}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Entry Date</label>
            <input
              className="input"
              type="date"
              value={date}
              onChange={(e) => {
                setDate(e.target.value);
                setPage(0);
              }}
            />
          </div>
          <div className="form-group">
            <label style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', paddingBottom: '0.5rem' }}>
              <input
                type="checkbox"
                checked={openOnly}
                onChange={(e) => {
                  setOpenOnly(e.target.checked);
                  setPage(0);
                }}
              />
              <span className="form-label" style={{ margin: 0 }}>Show active (not exited) only</span>
            </label>
          </div>
        </div>

        {loading ? (
          <LoadingSpinner />
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Student ID</th>
                  <th>Name</th>
                  <th>Current Status</th>
                  <th>Entry Time</th>
                  <th>Entry Guard</th>
                  <th>Exit Time</th>
                  <th>Exit Guard</th>
                  <th>Remarks</th>
                </tr>
              </thead>
              <tbody>
                {logs.length === 0 ? (
                  <tr>
                    <td colSpan={8} style={{ textAlign: 'center', color: 'var(--text-light)' }}>
                      No gate logs found.
                    </td>
                  </tr>
                ) : (
                  logs.map((log) => (
                    <tr key={log.id}>
                      <td><strong>{log.studentCode}</strong></td>
                      <td>{log.studentName}</td>
                      <td><StatusBadge status={log.exitTime ? 'OUTSIDE' : 'INSIDE'} /></td>
                      <td>{new Date(log.entryTime).toLocaleString()}</td>
                      <td>{log.entryAdminName}</td>
                      <td>{log.exitTime ? new Date(log.exitTime).toLocaleString() : 'Still Inside'}</td>
                      <td>{log.exitAdminName || '—'}</td>
                      <td>{log.remarks || '—'}</td>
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
