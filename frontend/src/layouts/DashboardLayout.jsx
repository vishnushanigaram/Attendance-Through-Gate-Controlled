import { useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import {
  BarChart3,
  BookOpen,
  ClipboardCheck,
  History,
  LogOut,
  Menu,
  ShieldCheck,
  Users,
  GraduationCap,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const NAV_BY_ROLE = {
  GATE_ADMIN: [
    { to: '/gate/dashboard', label: 'Gate Control', icon: ShieldCheck },
    { to: '/gate/history', label: 'Gate History', icon: History },
    { to: '/gate/students', label: 'Manage Students', icon: Users },
    { to: '/gate/academics', label: 'Academics & Faculty', icon: BookOpen },
    { to: '/gate/reports', label: 'Campus Reports', icon: BarChart3 },
  ],
  FACULTY: [
    { to: '/faculty/dashboard', label: 'Assigned Classes', icon: BookOpen },
    { to: '/faculty/mark-attendance', label: 'Mark Attendance', icon: ClipboardCheck },
    { to: '/faculty/history', label: 'Session History', icon: History },
  ],
  STUDENT: [
    { to: '/student/dashboard', label: 'My Dashboard', icon: GraduationCap },
    { to: '/student/history', label: 'Attendance History', icon: History },
  ],
};

export default function DashboardLayout({ title, children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const navItems = NAV_BY_ROLE[user?.role] || [];

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-icon">
            <ShieldCheck size={20} />
          </div>
          <div>
            <div className="brand-title">CampusGate</div>
            <div className="brand-sub">Gate-Controlled Attendance</div>
          </div>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={() => setSidebarOpen(false)}
                className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
              >
                <Icon size={18} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          <div className="user-chip">
            <div className="user-chip-name">{user?.fullName}</div>
            <div className="user-chip-role">
              {user?.role?.replace('_', ' ')} {user?.code ? `• ${user.code}` : ''}
            </div>
          </div>
          <button type="button" className="btn btn-outline btn-sm" onClick={handleLogout} style={{ width: '100%' }}>
            <LogOut size={15} />
            Sign Out
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <button
              type="button"
              className="btn btn-outline btn-sm mobile-menu-btn"
              onClick={() => setSidebarOpen((prev) => !prev)}
            >
              <Menu size={18} />
            </button>
            <h1 className="topbar-title">{title}</h1>
          </div>
          <span className="badge badge-info">{user?.role}</span>
        </header>

        <main className="content-wrap">{children}</main>
      </div>
    </div>
  );
}
