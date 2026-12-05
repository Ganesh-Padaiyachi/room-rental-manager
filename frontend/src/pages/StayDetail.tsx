import { FormEvent, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';
import type { DepositTransaction, MonthlyRecord, StaySummary } from '../api/types';

function formatMoney(n: number) {
  return `₹${n.toLocaleString('en-IN')}`;
}

export default function StayDetail() {
  const { id } = useParams();
  const stayId = Number(id);
  const [stay, setStay] = useState<StaySummary | null>(null);
  const [deposits, setDeposits] = useState<DepositTransaction[]>([]);
  const [monthly, setMonthly] = useState<MonthlyRecord[]>([]);
  const [tab, setTab] = useState<'deposit' | 'monthly'>('deposit');
  const [error, setError] = useState<string | null>(null);

  const [depForm, setDepForm] = useState({
    type: 'PAYMENT',
    amount: '',
    transactionDate: '',
    notes: '',
  });

  const dueMonth = new Date();
  dueMonth.setMonth(dueMonth.getMonth() - 1);

  const [monthForm, setMonthForm] = useState({
    year: dueMonth.getFullYear(),
    month: dueMonth.getMonth() + 1,
    chargeType: 'RENT',
    expectedAmount: '',
    paid: false,
    paymentDate: '',
    paymentNotes: '',
    subMeterUnits: '',
    meterReadingNotes: '',
    combinedWithNote: '',
  });

  const load = () => {
    Promise.all([api.stay(stayId), api.deposits(stayId), api.monthly(stayId)])
      .then(([s, d, m]) => {
        setStay(s);
        setDeposits(d);
        setMonthly(m);
      })
      .catch((e) => setError(e.message));
  };

  useEffect(() => {
    load();
  }, [stayId]);

  const submitDeposit = async (e: FormEvent) => {
    e.preventDefault();
    await api.addDeposit(stayId, {
      type: depForm.type,
      amount: Number(depForm.amount),
      transactionDate: depForm.transactionDate || null,
      notes: depForm.notes || null,
    });
    setDepForm({ type: 'PAYMENT', amount: '', transactionDate: '', notes: '' });
    load();
  };

  const submitMonthly = async (e: FormEvent) => {
    e.preventDefault();
    await api.upsertMonthly({
      stayId,
      year: monthForm.year,
      month: monthForm.month,
      chargeType: monthForm.chargeType,
      expectedAmount: monthForm.expectedAmount ? Number(monthForm.expectedAmount) : null,
      paid: monthForm.paid,
      paymentDate: monthForm.paymentDate || null,
      paymentNotes: monthForm.paymentNotes || null,
      subMeterUnits: monthForm.subMeterUnits ? Number(monthForm.subMeterUnits) : null,
      meterReadingNotes: monthForm.meterReadingNotes || null,
      combinedWithNote: monthForm.combinedWithNote || null,
    });
    load();
  };

  if (error) return <div className="error">{error}</div>;
  if (!stay) return <p className="loading">Loading…</p>;

  return (
    <>
      <header className="page-header">
        <div>
          <p className="eyebrow">Resident profile</p>
          <h1 className="page-title">{stay.guestName}</h1>
          <p className="page-subtitle">
            {stay.roomName}
            {stay.status === 'LEFT' ? ' · Former resident' : ' · Active resident'}
          </p>
        </div>
        <Link className="header-action" to="/">
          <span>← Overview</span>
        </Link>
      </header>

      <div className="card" style={{ marginBottom: '1rem', maxWidth: 520 }}>
        <div className="stat-row">
          <span>Agreement deposit</span>
          <span>{formatMoney(stay.agreementDeposit)}</span>
        </div>
        <div className="stat-row">
          <span>Agreement rent / month</span>
          <span>{formatMoney(stay.agreementRent)}</span>
        </div>
        <div className="stat-row">
          <span>Stay period</span>
          <span>
            {stay.startDate} → {stay.endDate ?? 'Present'}
          </span>
        </div>
        <div className="stat-row">
          <span>Deposit paid</span>
          <span>
            {formatMoney(stay.deposit.totalPaid)} (pending {formatMoney(stay.deposit.pending)})
          </span>
        </div>
        <div className="stat-row">
          <span>Deposit returned</span>
          <span>{formatMoney(stay.deposit.totalReturned)}</span>
        </div>
        {stay.comments && (
          <p style={{ marginTop: '0.75rem', color: 'var(--muted)', fontSize: '0.9rem' }}>{stay.comments}</p>
        )}
      </div>

      <div className="tabs">
        <button type="button" className={tab === 'deposit' ? 'active' : ''} onClick={() => setTab('deposit')}>
          Deposit
        </button>
        <button type="button" className={tab === 'monthly' ? 'active' : ''} onClick={() => setTab('monthly')}>
          Rent &amp; electricity
        </button>
      </div>

      {tab === 'deposit' && (
        <>
          <table className="data" style={{ marginBottom: '1rem', maxWidth: 700 }}>
            <thead>
              <tr>
                <th>Type</th>
                <th>Amount</th>
                <th>Date</th>
                <th>Notes</th>
              </tr>
            </thead>
            <tbody>
              {deposits.map((d) => (
                <tr key={d.id}>
                  <td>{d.type}</td>
                  <td>{formatMoney(d.amount)}</td>
                  <td>{d.transactionDate ?? '—'}</td>
                  <td>{d.notes ?? '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <form className="form-grid card" onSubmit={submitDeposit}>
            <h3 style={{ margin: 0 }}>Add deposit entry</h3>
            <label>
              Type
              <select value={depForm.type} onChange={(e) => setDepForm({ ...depForm, type: e.target.value })}>
                <option value="PAYMENT">Payment</option>
                <option value="RETURN">Return</option>
                <option value="DEDUCTION">Deduction</option>
              </select>
            </label>
            <label>
              Amount
              <input
                type="number"
                required
                value={depForm.amount}
                onChange={(e) => setDepForm({ ...depForm, amount: e.target.value })}
              />
            </label>
            <label>
              Date
              <input
                type="date"
                value={depForm.transactionDate}
                onChange={(e) => setDepForm({ ...depForm, transactionDate: e.target.value })}
              />
            </label>
            <label>
              Notes
              <textarea
                rows={2}
                value={depForm.notes}
                onChange={(e) => setDepForm({ ...depForm, notes: e.target.value })}
              />
            </label>
            <button type="submit" className="btn">
              Save
            </button>
          </form>
        </>
      )}

      {tab === 'monthly' && (
        <>
          <table className="data" style={{ marginBottom: '1rem' }}>
            <thead>
              <tr>
                <th>Period</th>
                <th>Type</th>
                <th>Expected</th>
                <th>Paid</th>
                <th>Payment date</th>
                <th>Notes</th>
                <th>Sub-meter units</th>
              </tr>
            </thead>
            <tbody>
              {monthly.map((m) => (
                <tr key={m.id}>
                  <td>
                    {m.month}/{m.year}
                  </td>
                  <td>{m.chargeType}</td>
                  <td>{m.expectedAmount != null ? formatMoney(m.expectedAmount) : '—'}</td>
                  <td>{m.paid ? 'Yes' : 'No'}</td>
                  <td>{m.paymentDate ?? '—'}</td>
                  <td className="cell-text">{m.paymentNotes ?? '—'}</td>
                  <td>{m.subMeterUnits ?? '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <form className="form-grid card" onSubmit={submitMonthly}>
            <h3 style={{ margin: 0 }}>Record rent or electricity</h3>
            <label>
              Year
              <input
                type="number"
                value={monthForm.year}
                onChange={(e) => setMonthForm({ ...monthForm, year: Number(e.target.value) })}
              />
            </label>
            <label>
              Month
              <input
                type="number"
                min={1}
                max={12}
                value={monthForm.month}
                onChange={(e) => setMonthForm({ ...monthForm, month: Number(e.target.value) })}
              />
            </label>
            <label>
              Type
              <select
                value={monthForm.chargeType}
                onChange={(e) => setMonthForm({ ...monthForm, chargeType: e.target.value })}
              >
                <option value="RENT">Rent</option>
                <option value="ELECTRICITY">Electricity</option>
              </select>
            </label>
            <label>
              Expected amount
              <input
                type="number"
                value={monthForm.expectedAmount}
                onChange={(e) => setMonthForm({ ...monthForm, expectedAmount: e.target.value })}
              />
            </label>
            <label>
              <input
                type="checkbox"
                checked={monthForm.paid}
                onChange={(e) => setMonthForm({ ...monthForm, paid: e.target.checked })}
              />{' '}
              Mark as paid
            </label>
            <label>
              Payment date
              <input
                type="date"
                value={monthForm.paymentDate}
                onChange={(e) => setMonthForm({ ...monthForm, paymentDate: e.target.value })}
              />
            </label>
            <label>
              Payment notes (e.g. 8k paid on 7/12/2025)
              <textarea
                rows={2}
                value={monthForm.paymentNotes}
                onChange={(e) => setMonthForm({ ...monthForm, paymentNotes: e.target.value })}
              />
            </label>
            <label>
              Sub-meter units
              <input
                type="number"
                value={monthForm.subMeterUnits}
                onChange={(e) => setMonthForm({ ...monthForm, subMeterUnits: e.target.value })}
              />
            </label>
            <label>
              Meter reading notes
              <textarea
                rows={2}
                value={monthForm.meterReadingNotes}
                onChange={(e) => setMonthForm({ ...monthForm, meterReadingNotes: e.target.value })}
              />
            </label>
            <label>
              Combined with note
              <input
                value={monthForm.combinedWithNote}
                onChange={(e) => setMonthForm({ ...monthForm, combinedWithNote: e.target.value })}
              />
            </label>
            <button type="submit" className="btn">
              Save monthly record
            </button>
          </form>
        </>
      )}
    </>
  );
}
