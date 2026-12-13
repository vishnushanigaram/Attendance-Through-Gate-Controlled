import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { ShieldCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { getHomePathForRole } from '../routes/ProtectedRoute';
import { extractErrorMessage } from '../api/axiosClient';

export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();

  const [usernameOrEmail, setUsernameOrEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (user) {
    return <Navigate to={getHomePathForRole(user.role)} replace />;
  }

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const loggedInUser = await login(usernameOrEmail, password);
      navigate(getHomePathForRole(loggedInUser.role), { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, 'Invalid credentials. Please try again.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '1.25rem' }}>
          <div className="brand-icon">
            <ShieldCheck size={22} />
          </div>
          <div>
            <h1 style={{ fontSize: '1.25rem', fontWeight: 800 }}>CampusGate Portal</h1>
            <p style={{ fontSize: '0.82rem', color: 'var(--text-light)' }}>
              Gate-Controlled Campus Attendance System
            </p>
          </div>
        </div>

        {error && (
          <div className="alert alert-error" style={{ marginBottom: '1rem' }}>
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '0.95rem' }}>
          <div className="form-group">
            <label className="form-label" htmlFor="usernameOrEmail">
              Username or Email
            </label>
            <input
              id="usernameOrEmail"
              className="input"
              type="text"
              value={usernameOrEmail}
              onChange={(e) => setUsernameOrEmail(e.target.value)}
              placeholder="e.g. gateadmin, faculty1, or student1"
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="password">
              Password
            </label>
            <input
              id="password"
              className="input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
              required
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting} style={{ marginTop: '0.25rem' }}>
            {submitting ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="demo-box">
          <div style={{ fontWeight: 700, marginBottom: '0.35rem', color: 'var(--text)' }}>
            Sample Seeded Accounts (Dev Mode)
          </div>
          <div>Gate Admin: <code>gateadmin</code> / <code>Admin@123</code></div>
          <div>Faculty: <code>faculty1</code> / <code>Faculty@123</code></div>
          <div>Student: <code>student1</code> / <code>Student@123</code></div>
        </div>
      </div>
    </div>
  );
}
