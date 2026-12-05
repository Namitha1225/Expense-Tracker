import { apiClient } from './client';
import { DashboardSummary } from '../types';

export const analyticsApi = {
  getSummary: async (month: string): Promise<DashboardSummary> => {
    const { data } = await apiClient.get<DashboardSummary>('/analytics/summary', {
      params: { month },
    });
    return data;
  },
};
