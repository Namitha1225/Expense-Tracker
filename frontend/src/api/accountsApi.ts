import { apiClient } from './client';
import { LinkedAccount, SyncResult } from '../types';

export interface LinkAccountPayload {
  aaProvider: string;
  bankName: string;
  maskedAccountNumber: string;
  upiVpa?: string;
}

export const accountsApi = {
  list: async (): Promise<LinkedAccount[]> => {
    const { data } = await apiClient.get<LinkedAccount[]>('/aa/accounts');
    return data;
  },

  link: async (payload: LinkAccountPayload): Promise<LinkedAccount> => {
    const { data } = await apiClient.post<LinkedAccount>('/aa/accounts/link', payload);
    return data;
  },

  sync: async (accountId: string): Promise<SyncResult> => {
    const { data } = await apiClient.post<SyncResult>(`/aa/accounts/${accountId}/sync`);
    return data;
  },
};
