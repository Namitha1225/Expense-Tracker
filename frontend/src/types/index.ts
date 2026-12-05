export type TransactionType = 'DEBIT' | 'CREDIT';

export type PaymentMode = 'UPI' | 'NEFT' | 'IMPS' | 'CARD' | 'ATM' | 'NETBANKING';

export type ExpenseCategory =
  | 'FOOD'
  | 'TRAVEL'
  | 'BILLS'
  | 'SHOPPING'
  | 'TRANSFERS'
  | 'HEALTH'
  | 'ENTERTAINMENT'
  | 'INCOME'
  | 'OTHER';

export type SyncSource = 'SMS' | 'ACCOUNT_AGGREGATOR' | 'MANUAL';

export type ConsentStatus = 'ACTIVE' | 'PENDING' | 'REVOKED';

export interface AuthUser {
  userId: string;
  fullName: string;
  email: string;
  monthlyBudgetLimit: number;
}

export interface AuthResponse extends AuthUser {
  token: string;
}

export interface Transaction {
  id: string;
  amount: number;
  type: TransactionType;
  paymentMode: PaymentMode;
  category: ExpenseCategory;
  merchantName: string;
  upiVpa: string | null;
  utrNumber: string | null;
  accountMask: string | null;
  rawNarration: string;
  syncSource: SyncSource;
  transactionTime: string;
}

export interface SyncResult {
  ingestedCount: number;
  deduplicatedCount: number;
  message: string;
  transactions: Transaction[];
}

export interface CategoryBreakdown {
  category: ExpenseCategory;
  amount: number;
  percentage: number;
  transactionCount: number;
}

export interface SpendingTrendPoint {
  label: string;
  dateKey: string;
  debitAmount: number;
  creditAmount: number;
}

export interface PaymentModeRatio {
  upiAmount: number;
  bankTransferAmount: number;
  cardAmount: number;
  otherAmount: number;
  upiSharePercent: number;
  bankTransferSharePercent: number;
  cardSharePercent: number;
}

export interface DashboardSummary {
  month: string;
  totalMonthlySpend: number;
  totalMonthlyIncome: number;
  totalBudget: number;
  remainingBudget: number;
  totalUpiSpend: number;
  highestSpendCategory: ExpenseCategory | null;
  highestSpendCategoryAmount: number;
  paymentModeRatio: PaymentModeRatio;
  categoryBreakdown: CategoryBreakdown[];
  dailyTrend: SpendingTrendPoint[];
  monthlyTrend: SpendingTrendPoint[];
}

export interface BudgetStatus {
  id: string;
  category: ExpenseCategory;
  budgetMonth: string;
  monthlyLimit: number;
  spentAmount: number;
  remainingAmount: number;
  utilizationPercent: number;
  alertLevel: 'SAFE' | 'WARNING' | 'EXCEEDED';
}

export interface LinkedAccount {
  id: string;
  aaProvider: string;
  consentHandle: string;
  consentStatus: ConsentStatus;
  bankName: string;
  maskedAccountNumber: string;
  upiVpa: string | null;
  lastSyncedAt: string | null;
  createdAt: string;
}

export const EXPENSE_CATEGORIES: ExpenseCategory[] = [
  'FOOD',
  'TRAVEL',
  'BILLS',
  'SHOPPING',
  'TRANSFERS',
  'HEALTH',
  'ENTERTAINMENT',
  'INCOME',
  'OTHER',
];

export const PAYMENT_MODES: PaymentMode[] = [
  'UPI',
  'NEFT',
  'IMPS',
  'CARD',
  'ATM',
  'NETBANKING',
];
