import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import type { RentMatrix } from '../api/types';

export default function RentMatrixPage() {
  const [matrix, setMatrix] = useState<RentMatrix | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .matrix()
      .then(setMatrix)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p className="loading">Loading matrix…</p>;
  if (error || !matrix) return <div className="error">{error ?? 'Failed to load'}</div>;

  const activeCols = matrix.columns.filter((c) => c.status === 'ACTIVE');

  return (
    <>
      <h2 className="page-title">Rent &amp; electricity matrix</h2>
      <p style={{ color: 'var(--muted)', marginTop: '-0.75rem', marginBottom: '1rem' }}>
        Spreadsheet-style view matching your Numbers &quot;Rents&quot; sheet. Click a guest name to edit details.
      </p>
      <div style={{ overflowX: 'auto' }}>
        <table className="data">
          <thead>
            <tr>
              <th>Period</th>
              {activeCols.map((c) => (
                <th key={c.id}>
                  <Link to={`/stays/${c.id}`}>{c.roomName}</Link>
                  <br />
                  <small>{c.guestName}</small>
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {matrix.rows.map((row) => (
              <tr key={row.rowKey}>
                <th>{row.label}</th>
                {activeCols.map((col) => {
                  const cell = matrix.cells[row.rowKey]?.[String(col.id)];
                  const cls = cell?.paid ? 'paid' : cell ? 'pending' : '';
                  return (
                    <td key={col.id} className={cls}>
                      {cell ? <div className="cell-text">{cell.displayText}</div> : '—'}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
