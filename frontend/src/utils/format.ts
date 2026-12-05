import { ExpenseCategory } from '../types';

const inrFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  minimumFractionDigits: 0,
  maximumFractionDigits: 2,
});

const inrCompactFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 0,
});

export function formatINR(amount: number | null | undefined, compact = false): string {
  const safe = Number.isFinite(amount) ? (amount as number) : 0;
  return compact ? inrCompactFormatter.format(safe) : inrFormatter.format(safe);
}

export function formatDateTimeIST(iso: string): string {
  const date = new Date(iso);
  return new Intl.DateTimeFormat('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    hour12: true,
    timeZone: 'Asia/Kolkata',
  }).format(date);
}

export function getCurrentMonthKey(): string {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  return `${year}-${month}`;
}

export const CATEGORY_COLORS: Record<ExpenseCategory, string> = {
  FOOD: '#10B981',
  TRAVEL: '#38BDF8',
  BILLS: '#F59E0B',
  SHOPPING: '#A855F7',
  TRANSFERS: '#6366F1',
  HEALTH: '#EC4899',
  ENTERTAINMENT: '#F97316',
  INCOME: '#22C55E',
  OTHER: '#64748B',
};

export const CATEGORY_LABELS: Record<ExpenseCategory, string> = {
  FOOD: 'Food & Dining',
  TRAVEL: 'Travel & Fuel',
  BILLS: 'Bills & Utilities',
  SHOPPING: 'Shopping',
  TRANSFERS: 'Bank Transfers',
  HEALTH: 'Health & Medical',
  ENTERTAINMENT: 'Entertainment',
  INCOME: 'Income & Credits',
  OTHER: 'Other',
};
