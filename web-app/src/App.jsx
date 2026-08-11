import React, { useState, useEffect } from 'react';
import { HashRouter as Router, Routes, Route, Link, useLocation } from 'react-router-dom';
import { LayoutDashboard, FileText, Settings as SettingsIcon, LogOut, Target, Mail, Sun, Moon } from 'lucide-react';
import Dashboard from './pages/Dashboard';
import Builder from './pages/Builder';
import Settings from './pages/Settings';
import AtsScore from './pages/AtsScore';
import CoverLetter from './pages/CoverLetter';
import Login from './pages/Login';
import SignUp from './pages/SignUp';
import SharedViewer from './pages/SharedViewer';

const SidebarLink = ({ to, icon: Icon, children }) => {
  const location = useLocation();
  const isActive = location.pathname === to;
  return (
    <Link to={to} className={`btn ${isActive ? 'btn-primary' : 'btn-secondary'}`} style={{ justifyContent: 'flex-start', border: 'none', background: isActive ? '' : 'transparent' }}>
      <Icon size={20} /> {children}
    </Link>
  );
};

const AppContent = () => {
  const location = useLocation();
  const isStandalonePage = location.pathname === '/login' || location.pathname === '/signup' || location.pathname === '/view';

  const [isDarkMode, setIsDarkMode] = useState(() => {
    const saved = localStorage.getItem('resumeai-theme');
    return saved ? saved === 'dark' : true;
  });

  useEffect(() => {
    if (isDarkMode) {
      document.documentElement.removeAttribute('data-theme');
      localStorage.setItem('resumeai-theme', 'dark');
    } else {
      document.documentElement.setAttribute('data-theme', 'light');
      localStorage.setItem('resumeai-theme', 'light');
    }
  }, [isDarkMode]);

  return (
    <div className={isStandalonePage ? "" : "app-layout"}>
      {!isStandalonePage && (
        <aside className="sidebar">
          <div style={{ padding: '1.5rem', borderBottom: '1px solid var(--surface-border)' }}>
            <h2 style={{ fontSize: '1.25rem', margin: 0, display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <div style={{ width: '2rem', height: '2rem', background: 'linear-gradient(135deg, var(--primary-color), var(--accent-color))', borderRadius: '0.5rem' }}></div>
              Resume Ai
            </h2>
          </div>
          <nav style={{ flex: 1, padding: '1rem', display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <SidebarLink to="/" icon={LayoutDashboard}>Dashboard</SidebarLink>
            <SidebarLink to="/builder" icon={FileText}>Resume Builder</SidebarLink>
            <SidebarLink to="/ats-score" icon={Target}>ATS Analysis</SidebarLink>
            <SidebarLink to="/cover-letter" icon={Mail}>Cover Letter</SidebarLink>
            <SidebarLink to="/settings" icon={SettingsIcon}>Settings</SidebarLink>
          </nav>
          <div style={{ padding: '1rem', borderTop: '1px solid var(--surface-border)', display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <button 
              className="btn btn-secondary" 
              style={{ width: '100%', justifyContent: 'flex-start', border: 'none', background: 'transparent' }}
              onClick={() => setIsDarkMode(!isDarkMode)}
            >
              {isDarkMode ? <Sun size={20} /> : <Moon size={20} />} 
              {isDarkMode ? 'Light Mode' : 'Dark Mode'}
            </button>
            <Link to="/login" className="btn btn-secondary" style={{ width: '100%', justifyContent: 'flex-start', border: 'none', background: 'transparent', color: 'var(--accent-color)' }}>
              <LogOut size={20} /> Logout
            </Link>
          </div>
        </aside>
      )}

      <main className={isStandalonePage ? "" : "main-content"}>
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/builder" element={<Builder />} />
          <Route path="/ats-score" element={<AtsScore />} />
          <Route path="/cover-letter" element={<CoverLetter />} />
          <Route path="/settings" element={<Settings />} />
          <Route path="/login" element={<Login />} />
          <Route path="/signup" element={<SignUp />} />
          <Route path="/view" element={<SharedViewer />} />
        </Routes>
      </main>
    </div>
  );
};

const App = () => {
  return (
    <Router>
      <AppContent />
    </Router>
  );
};

export default App;

