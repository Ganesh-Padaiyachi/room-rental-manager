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

  if (loading) return <p className="loading">Loading dashboard…</p>;
  if (error) return <div className="error">Cannot reach backend. Start Spring Boot on port 8080.<br />{error}</div>;

  return (
    <>
      <h2 className="page-title">Active guests</h2>
      <div className="grid-cards">
        {stays.map((s) => (
          <Link key={s.id} to={`/stays/${s.id}`} style={{ color: 'inherit' }}>
            <article className="card">
              <h3>{s.guestName}</h3>
              <div className="room">{s.roomName}</div>
              <div className="stat-row">
                <span>Deposit</span>
                <span>
                  {formatMoney(s.deposit.totalPaid)} / {formatMoney(s.deposit.agreementDeposit)}
                  {s.deposit.fullyPaid ? (
                    <span className="badge paid" style={{ marginLeft: 6 }}>
                      Paid
                    </span>
                  ) : (
                    <span className="badge pending" style={{ marginLeft: 6 }}>
                      {formatMoney(s.deposit.pending)} due
                    </span>
                  )}
                </span>
              </div>
              <div className="stat-row">
                <span>Monthly rent</span>
                <span>{formatMoney(s.agreementRent)}</span>
              </div>
              <div className="stat-row">
                <span>This month rent</span>
                <span>
                  {s.currentRent?.paid ? (
                    <span className="badge paid">Paid</span>
                  ) : (
                    <span className="badge pending">Pending</span>
                  )}
                </span>
              </div>
              <div className="stat-row">
                <span>This month electricity</span>
                <span>
                  {s.currentElectricity?.paid ? (
                    <span className="badge paid">Paid</span>
                  ) : (
                    <span className="badge pending">Pending</span>
                  )}
                </span>
              </div>
              <div className="stat-row">
                <span>Since</span>
                <span>{s.startDate}</span>
              </div>
            </article>
          </Link>
        ))}
      </div>
      {stays.length === 0 && <p className="loading">No active guests.</p>}
    </>
  );
}
