import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import type { StaySummary } from '../api/types';

function formatMoney(n: number) {
  return `₹${n.toLocaleString('en-IN')}`;
}

export default function Dashboard() {
  const [stays, setStays] = useState<StaySummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .dashboard()
      .then(setStays)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loading-state"><div className="spinner" /><span>Loading dashboard…</span></div>;
  if (error) return <div className="error-state">Cannot reach backend. Start Spring Boot on port 8080.<br />{error}</div>;

  const rentPending = stays.filter((stay) => !stay.currentRent?.paid).length;
  const electricityPending = stays.filter((stay) => !stay.currentElectricity?.paid).length;
  const monthlyRent = stays.reduce((sum, stay) => sum + stay.agreementRent, 0);

  return (
    <>
      <header className="page-header">
        <div>
          <p className="eyebrow">Overview</p>
          <h1 className="page-title">Good morning, Ganesh</h1>
          <p className="page-subtitle">Here’s what’s happening across your properties today.</p>
        </div>
        <Link className="header-action" to="/matrix">View rent matrix <span>→</span></Link>
      </header>

      <section className="metrics-grid" aria-label="Property summary">
        <article className="metric-card">
          <div className="metric-icon violet">⌂</div>
          <div><span>Active residents</span><strong>{stays.length}</strong></div>
        </article>
        <article className="metric-card">
          <div className="metric-icon blue">₹</div>
          <div><span>Monthly rent</span><strong>{formatMoney(monthlyRent)}</strong></div>
        </article>
        <article className="metric-card">
          <div className="metric-icon amber">●</div>
          <div><span>Rent pending</span><strong>{rentPending}</strong></div>
        </article>
        <article className="metric-card">
          <div className="metric-icon teal">⚡</div>
          <div><span>Electricity pending</span><strong>{electricityPending}</strong></div>
        </article>
      </section>

      <section>
        <div className="section-heading">
          <div><h2>Active residents</h2><p>{stays.length} residents currently staying</p></div>
        </div>
        <div className="resident-grid">
          {stays.map((s) => (
            <Link key={s.id} to={`/stays/${s.id}`} className="resident-card">
              <div className="resident-card-top">
                <div className="resident-avatar">{s.guestName.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</div>
                <div className="resident-name"><h3>{s.guestName}</h3><span>{s.roomName}</span></div>
                <span className="card-arrow">›</span>
              </div>
              <div className="resident-body">
                <div className="amount-row">
                  <span>Monthly rent</span>
                  <strong>{formatMoney(s.agreementRent)}</strong>
                </div>
                <div className="payment-row">
                  <div>
                    <span>{s.currentRent ? new Date(s.currentRent.year, s.currentRent.month - 1).toLocaleString('en-IN', { month: 'short' }) + ' rent' : 'Rent due'}</span>
                    {s.currentRent?.paid ? <b className="status paid">Paid{s.currentRent.paymentDate ? ` · ${(() => { const [year, month, day] = s.currentRent.paymentDate.split('-').map(Number); return new Date(year, month - 1, day).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' }); })()}` : ''}</b> : <b className="status pending">Pending</b>}
                  </div>
                  <div><span>Deposit</span>{s.deposit.fullyPaid ? <b className="status paid">Paid</b> : <b className="status pending">{formatMoney(s.deposit.pending)} due</b>}</div>
                  <div><span>Electricity</span>{s.currentElectricity?.paid ? <b className="status paid">Paid</b> : <b className="status pending">Pending</b>}</div>
                </div>
              </div>
            </Link>
          ))}
        </div>
        {stays.length === 0 && <div className="empty-state">No active residents.</div>}
      </section>
    </>
  );
}
