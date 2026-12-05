import { apiClient } from './client';
import { ExpenseCategory, PaymentMode, SyncResult, Transaction } from '../types';

export interface TransactionFilters {
  search?: string;
  category?: ExpenseCategory | '';
  paymentMode?: PaymentMode | '';
  fromDate?: string;
  toDate?: string;
}

export const transactionsApi = {
  list: async (filters: TransactionFilters): Promise<Transaction[]> => {
    const params: Record<string, string> = {};
    if (filters.search?.trim()) params.search = filters.search.trim();
    if (filters.category) params.category = filters.category;
    if (filters.paymentMode) params.paymentMode = filters.paymentMode;
    if (filters.fromDate) params.fromDate = filters.fromDate;
    if (filters.toDate) params.toDate = filters.toDate;

    const { data } = await apiClient.get<Transaction[]>('/transactions', { params });
    return data;
  },

  parseSms: async (smsText: string): Promise<SyncResult> => {
    const { data } = await apiClient.post<SyncResult>('/transactions/parse-sms', { smsText });
    return data;
  },

  updateCategory: async (id: string, category: ExpenseCategory): Promise<Transaction> => {
    const { data } = await apiClient.patch<Transaction>(`/transactions/${id}/category`, { category });
    return data;
  },

  remove: async (id: string): Promise<void> => {
    await apiClient.delete(`/transactions/${id}`);
  },
};
