import type {
  CancelledAgreement,
  DepositTransaction,
  MonthlyRecord,
  RentMatrix,
  Room,
  RoomContact,
  StaySummary,
} from './types';

const BASE = '/api';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...init?.headers },
    ...init,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `Request failed: ${res.status}`);
  }
  if (res.status === 204) return undefined as T;
  return res.json();
}

export const api = {
  dashboard: () => request<StaySummary[]>('/dashboard'),
  stays: (status?: 'ALL') =>
    request<StaySummary[]>(status === 'ALL' ? '/stays?status=ALL' : '/stays'),
  stay: (id: number) => request<StaySummary>(`/stays/${id}`),
  rooms: () => request<Room[]>('/rooms'),
  deposits: (stayId: number) => request<DepositTransaction[]>(`/stays/${stayId}/deposits`),
  monthly: (stayId: number) => request<MonthlyRecord[]>(`/stays/${stayId}/monthly`),
  matrix: (fromYear = 2025, fromMonth = 10, toYear = 2026, toMonth = 7) =>
    request<RentMatrix>(
      `/matrix?fromYear=${fromYear}&fromMonth=${fromMonth}&toYear=${toYear}&toMonth=${toMonth}`
    ),
  contacts: () => request<RoomContact[]>('/contacts'),
  cancelled: () => request<CancelledAgreement[]>('/cancelled'),
  createStay: (body: unknown) =>
    request<StaySummary>('/stays', { method: 'POST', body: JSON.stringify(body) }),
  updateStay: (id: number, body: unknown) =>
    request<StaySummary>(`/stays/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  addDeposit: (stayId: number, body: unknown) =>
    request<DepositTransaction>(`/stays/${stayId}/deposits`, {
      method: 'POST',
      body: JSON.stringify(body),
    }),
  upsertMonthly: (body: unknown) =>
    request<MonthlyRecord>('/monthly', { method: 'PUT', body: JSON.stringify(body) }),
};
