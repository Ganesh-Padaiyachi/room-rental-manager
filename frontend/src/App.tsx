import { NavLink, Route, Routes } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import RentMatrix from './pages/RentMatrix';
import StayDetail from './pages/StayDetail';
import Contacts from './pages/Contacts';
import History from './pages/History';

const navItems = [
  { to: '/', label: 'Overview', icon: 'grid' },
  { to: '/matrix', label: 'Rent matrix', icon: 'table' },
  { to: '/contacts', label: 'Residents', icon: 'users' },
  { to: '/history', label: 'History', icon: 'clock' },
];

function Icon({ name }: { name: string }) {
  const paths: Record<string, React.ReactNode> = {
    grid: <><rect x="3" y="3" width="7" height="7" rx="2"/><rect x="14" y="3" width="7" height="7" rx="2"/><rect x="3" y="14" width="7" height="7" rx="2"/><rect x="14" y="14" width="7" height="7" rx="2"/></>,
    table: <><rect x="3" y="4" width="18" height="16" rx="3"/><path d="M3 10h18M9 4v16"/></>,
    users: <><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75"/></>,
    clock: <><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></>,
  };
  return <svg className="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>;
}

export default function App() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">PG</div>
          <div>
            <strong>Roomly</strong>
            <span>Property manager</span>
          </div>
        </div>
        <nav className="nav-list" aria-label="Main navigation">
          {navItems.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.to === '/'}>
              <Icon name={item.icon} />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="avatar">GP</div>
          <div>
            <strong>Ganesh</strong>
            <span>Administrator</span>
          </div>
        </div>
      </aside>

      <main className="main-content">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/matrix" element={<RentMatrix />} />
          <Route path="/stays/:id" element={<StayDetail />} />
          <Route path="/contacts" element={<Contacts />} />
          <Route path="/history" element={<History />} />
        </Routes>
      </main>
    </div>
  );
}
