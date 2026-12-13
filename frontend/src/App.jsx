import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import ProtectedRoute, { getHomePathForRole } from './routes/ProtectedRoute';
import LoginPage from './pages/LoginPage';
import GateDashboardPage from './pages/gate/GateDashboardPage';
import GateHistoryPage from './pages/gate/GateHistoryPage';
import ManageStudentsPage from './pages/gate/ManageStudentsPage';
import ManageAcademicsPage from './pages/gate/ManageAcademicsPage';
import AdminReportsPage from './pages/gate/AdminReportsPage';
import FacultyDashboardPage from './pages/faculty/FacultyDashboardPage';
import MarkAttendancePage from './pages/faculty/MarkAttendancePage';
import FacultyHistoryPage from './pages/faculty/FacultyHistoryPage';
import StudentDashboardPage from './pages/student/StudentDashboardPage';
import StudentHistoryPage from './pages/student/StudentHistoryPage';

function RootRedirect() {
  const { user } = useAuth();
  return <Navigate to={user ? getHomePathForRole(user.role) : '/login'} replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />

          {/* Gate Security Admin Routes */}
          <Route
            path="/gate/dashboard"
            element={
              <ProtectedRoute allowedRoles={['GATE_ADMIN']}>
                <GateDashboardPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/gate/history"
            element={
              <ProtectedRoute allowedRoles={['GATE_ADMIN']}>
                <GateHistoryPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/gate/students"
            element={
              <ProtectedRoute allowedRoles={['GATE_ADMIN']}>
                <ManageStudentsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/gate/academics"
            element={
              <ProtectedRoute allowedRoles={['GATE_ADMIN']}>
                <ManageAcademicsPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/gate/reports"
            element={
              <ProtectedRoute allowedRoles={['GATE_ADMIN']}>
                <AdminReportsPage />
              </ProtectedRoute>
            }
          />

          {/* Faculty Routes */}
          <Route
            path="/faculty/dashboard"
            element={
              <ProtectedRoute allowedRoles={['FACULTY']}>
                <FacultyDashboardPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/faculty/mark-attendance"
            element={
              <ProtectedRoute allowedRoles={['FACULTY']}>
                <MarkAttendancePage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/faculty/history"
            element={
              <ProtectedRoute allowedRoles={['FACULTY']}>
                <FacultyHistoryPage />
              </ProtectedRoute>
            }
          />

          {/* Student Routes */}
          <Route
            path="/student/dashboard"
            element={
              <ProtectedRoute allowedRoles={['STUDENT']}>
                <StudentDashboardPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/student/history"
            element={
              <ProtectedRoute allowedRoles={['STUDENT']}>
                <StudentHistoryPage />
              </ProtectedRoute>
            }
          />

          <Route path="*" element={<RootRedirect />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
