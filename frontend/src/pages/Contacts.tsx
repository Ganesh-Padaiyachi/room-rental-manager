import { useEffect, useState } from 'react';
import { api } from '../api/client';
import type { RoomContact } from '../api/types';

export default function Contacts() {
  const [contacts, setContacts] = useState<RoomContact[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .contacts()
      .then(setContacts)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p className="loading">Loading…</p>;
  if (error) return <div className="error">{error}</div>;

  const byRoom = contacts.reduce<Record<string, RoomContact[]>>((acc, c) => {
    const key = c.room.name;
    if (!acc[key]) acc[key] = [];
    acc[key].push(c);
    return acc;
  }, {});

  return (
    <>
      <h2 className="page-title">Room directory</h2>
      <p style={{ color: 'var(--muted)', marginTop: '-0.75rem' }}>
        Contacts per room from your &quot;Paying Guests&quot; sheet (family members and phones).
      </p>
      <div className="grid-cards">
        {Object.entries(byRoom).map(([room, list]) => (
          <article key={room} className="card">
            <h3>{room}</h3>
            <ul style={{ margin: 0, paddingLeft: '1.1rem' }}>
              {list.map((c) => (
                <li key={c.id} style={{ marginBottom: '0.35rem' }}>
                  {c.name}
                  {c.primaryContact && (
                    <span className="badge paid" style={{ marginLeft: 6 }}>
                      Primary
                    </span>
                  )}
                  <br />
                  <small style={{ color: 'var(--muted)' }}>{c.phone ?? 'No phone'}</small>
                </li>
              ))}
            </ul>
          </article>
        ))}
      </div>
    </>
  );
}
