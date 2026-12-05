import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import type { CancelledAgreement, StaySummary } from '../api/types';

function formatMoney(n: number) {
  return `₹${n.toLocaleString('en-IN')}`;
}

export default function History() {
  const [left, setLeft] = useState<StaySummary[]>([]);
  const [cancelled, setCancelled] = useState<CancelledAgreement[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([api.stays('ALL'), api.cancelled()])
      .then(([all, c]) => {
        setLeft(all.filter((s) => s.status === 'LEFT'));
        setCancelled(c);
      })
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p className="loading">Loading…</p>;
  if (error) return <div className="error">{error}</div>;

  return (
    <>
      <header className="page-header">
        <div>
          <p className="eyebrow">Records</p>
          <h1 className="page-title">Guest history</h1>
          <p className="page-subtitle">Review past stays and cancelled agreements.</p>
        </div>
      </header>

      <h3>Guests who left</h3>
      <div className="grid-cards" style={{ marginBottom: '2rem' }}>
        {left.map((s) => (
          <Link key={s.id} to={`/stays/${s.id}`} style={{ color: 'inherit' }}>
            <article className="card">
              <h3>{s.guestName}</h3>
              <div className="room">{s.roomName}</div>
              <div className="stat-row">
                <span>Period</span>
                <span>
                  {s.startDate} → {s.endDate}
                </span>
              </div>
              <div className="stat-row">
                <span>Deposit settled</span>
                <span>{s.deposit.fullySettled ? 'Yes' : 'No'}</span>
              </div>
            </article>
          </Link>
        ))}
        {left.length === 0 && <p className="loading">No left guests recorded.</p>}
      </div>

      <h3>Cancelled agreements</h3>
      <table className="data">
        <thead>
          <tr>
            <th>Guest</th>
            <th>Room</th>
            <th>Deposit</th>
            <th>Rent</th>
            <th>Deposit history</th>
            <th>Refund notes</th>
          </tr>
        </thead>
        <tbody>
          {cancelled.map((c) => (
            <tr key={c.id}>
              <td>{c.guestName}</td>
              <td>{c.room.name}</td>
              <td>{formatMoney(c.agreementDeposit)}</td>
              <td>{formatMoney(c.agreementRent)}</td>
              <td className="cell-text">{c.depositHistory ?? '—'}</td>
              <td className="cell-text">{c.refundNotes ?? '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
