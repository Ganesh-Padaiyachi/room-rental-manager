import { NavLink, Route, Routes } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import RentMatrix from './pages/RentMatrix';
import StayDetail from './pages/StayDetail';
import Contacts from './pages/Contacts';
import History from './pages/History';

export default function App() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <h1>Paying Guests</h1>
        <nav>
          <NavLink to="/" end>
            Dashboard
          </NavLink>
          <NavLink to="/matrix">Rent Matrix</NavLink>
          <NavLink to="/contacts">Room Directory</NavLink>
          <NavLink to="/history">History</NavLink>
        </nav>
      </aside>
      <main className="main">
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
