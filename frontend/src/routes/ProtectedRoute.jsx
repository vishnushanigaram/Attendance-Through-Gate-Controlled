import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from '../components/LoadingSpinner';

export function getHomePathForRole(role) {
  switch (role) {
    case 'GATE_ADMIN':
      return '/gate/dashboard';
    case 'FACULTY':
      return '/faculty/dashboard';
    case 'STUDENT':
      return '/student/dashboard';
    default:
      return '/login';
  }
}

export default function ProtectedRoute({ allowedRoles, children }) {
  const { user, token, initializing } = useAuth();

  if (initializing) {
    return <LoadingSpinner label="Verifying session..." />;
  }

  if (!token || !user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to={getHomePathForRole(user.role)} replace />;
  }

  return children;
}
