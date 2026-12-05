export type StayStatus = 'ACTIVE' | 'LEFT';
export type ChargeType = 'RENT' | 'ELECTRICITY';
export type DepositTransactionType = 'PAYMENT' | 'RETURN' | 'DEDUCTION';

export interface DepositSummary {
  agreementDeposit: number;
  totalPaid: number;
  totalReturned: number;
  totalDeducted: number;
  pending: number;
  fullyPaid: boolean;
  fullySettled: boolean;
}

export interface MonthlyStatus {
  recordId: number;
  year: number;
  month: number;
  chargeType: ChargeType;
  expectedAmount: number | null;
  paid: boolean;
  paymentDate: string | null;
  paymentNotes: string | null;
  subMeterUnits: number | null;
  meterReadingNotes: string | null;
  combinedWithNote: string | null;
}

export interface StaySummary {
  id: number;
  guestId: number;
  guestName: string;
  guestPhone: string | null;
  roomId: number;
  roomName: string;
  startDate: string;
  endDate: string | null;
  status: StayStatus;
  agreementDeposit: number;
  agreementRent: number;
  comments: string | null;
  deposit: DepositSummary;
  currentRent: MonthlyStatus | null;
  currentElectricity: MonthlyStatus | null;
}

export interface Room {
  id: number;
  name: string;
  sortOrder: number;
  mainMeterId: string | null;
  subMeterId: string | null;
  electricityAccount: string | null;
}

export interface DepositTransaction {
  id: number;
  type: DepositTransactionType;
  amount: number;
  transactionDate: string | null;
  notes: string | null;
}

export interface MonthlyRecord {
  id: number;
  year: number;
  month: number;
  chargeType: ChargeType;
  expectedAmount: number | null;
  paid: boolean;
  paymentDate: string | null;
  paymentNotes: string | null;
  subMeterUnits: number | null;
  meterReadingNotes: string | null;
  combinedWithNote: string | null;
}

export interface MatrixRow {
  rowKey: string;
  label: string;
  chargeType: ChargeType;
  year: number;
  month: number;
}

export interface MatrixCell {
  stayId: number;
  recordId: number | null;
  paid: boolean;
  paymentDate: string | null;
  expectedAmount: number | null;
  displayText: string;
  subMeterUnits: number | null;
}

export interface RentMatrix {
  columns: StaySummary[];
  rows: MatrixRow[];
  cells: Record<string, Record<string, MatrixCell>>;
}

export interface RoomContact {
  id: number;
  room: Room;
  name: string;
  phone: string | null;
  primaryContact: boolean;
}

export interface CancelledAgreement {
  id: number;
  guestName: string;
  room: Room;
  agreementDeposit: number;
  agreementRent: number;
  depositHistory: string | null;
  refundNotes: string | null;
  cancelledDate: string | null;
}
