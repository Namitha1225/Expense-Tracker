import { apiClient } from './client';
import { BudgetStatus, ExpenseCategory } from '../types';

export const budgetsApi = {
  list: async (month: string): Promise<BudgetStatus[]> => {
    const { data } = await apiClient.get<BudgetStatus[]>('/budgets', { params: { month } });
    return data;
  },

  upsert: async (payload: {
    category: ExpenseCategory;
    budgetMonth: string;
    monthlyLimit: number;
  }): Promise<BudgetStatus> => {
    const { data } = await apiClient.put<BudgetStatus>('/budgets', payload);
    return data;
  },
};
