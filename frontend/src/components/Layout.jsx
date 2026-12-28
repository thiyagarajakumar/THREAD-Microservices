import { NavLink, useNavigate } from 'react-router-dom';
import {
  Home,
  Search,
  Bell,
  MessageCircle,
  User,
  LogOut,
  AtSign,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div>
          <div className="brand">
            <AtSign size={26} />
            <span>THREAD</span>
          </div>
          <nav className="nav-list">
            <NavLink to="/" end className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Home size={20} />
              <span className="nav-label">Home</span>
            </NavLink>
            <NavLink to="/search" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Search size={20} />
              <span className="nav-label">Search</span>
            </NavLink>
            <NavLink to="/notifications" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Bell size={20} />
              <span className="nav-label">Notifications</span>
            </NavLink>
            <NavLink to="/messages" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <MessageCircle size={20} />
              <span className="nav-label">Messages</span>
            </NavLink>
            <NavLink
              to={`/profile/${user?.id || 1}`}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
            >
              <User size={20} />
              <span className="nav-label">Profile</span>
            </NavLink>
          </nav>
        </div>

        <div className="sidebar-footer">
          <div style={{ padding: '0 12px 12px', fontSize: 13, color: 'var(--text-muted)' }}>
            Signed in as <strong style={{ color: 'var(--text)' }}>@{user?.username}</strong>
          </div>
          <button onClick={handleLogout} className="nav-item" style={{ width: '100%' }}>
            <LogOut size={20} />
            <span className="nav-label">Logout</span>
          </button>
        </div>
      </aside>

      <main className="main-content">
        <div className="feed-container">{children}</div>
      </main>
    </div>
  );
}
