import React, { useState } from 'react';
import { Building2, RefreshCw, Link2, CheckCircle2 } from 'lucide-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { LinkedAccount, SyncResult } from '../types';
import { accountsApi } from '../api/accountsApi';
import { formatDateTimeIST } from '../utils/format';

interface LinkedAccountsPanelProps {
  accounts: LinkedAccount[];
}

export const LinkedAccountsPanel: React.FC<LinkedAccountsPanelProps> = ({ accounts }) => {
  const [aaProvider, setAaProvider] = useState('FINVU');
  const [bankName, setBankName] = useState('HDFC Bank');
  const [maskedAccountNumber, setMaskedAccountNumber] = useState('XX4821');
  const [upiVpa, setUpiVpa] = useState('arjun@okhdfcbank');
  const [syncMessage, setSyncMessage] = useState<string | null>(null);
  const queryClient = useQueryClient();

  const linkMutation = useMutation({
    mutationFn: () =>
      accountsApi.link({
        aaProvider,
        bankName,
        maskedAccountNumber,
        upiVpa: upiVpa.trim() || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['accounts'] });
      setSyncMessage('Account Aggregator consent handle linked & activated.');
    },
  });

  const syncMutation = useMutation({
    mutationFn: (accountId: string) => accountsApi.sync(accountId),
    onSuccess: (res: SyncResult) => {
      setSyncMessage(res.message);
      queryClient.invalidateQueries({ queryKey: ['accounts'] });
      queryClient.invalidateQueries({ queryKey: ['transactions'] });
      queryClient.invalidateQueries({ queryKey: ['analytics'] });
      queryClient.invalidateQueries({ queryKey: ['budgets'] });
    },
  });

  const handleLink = (e: React.FormEvent) => {
    e.preventDefault();
    if (!bankName.trim() || !maskedAccountNumber.trim()) return;
    linkMutation.mutate();
  };

  return (
    <div className="rounded-2xl bg-surface-900 border border-slate-800/90 p-5 space-y-5">
      <div>
        <h3 className="text-sm font-semibold text-white">
          RBI Account Aggregator (Setu / Finvu) Handles
        </h3>
        <p className="text-xs text-slate-400">
          Link consent handles and pull bank/UPI statements via simulated AA FI fetch
        </p>
      </div>

      <form onSubmit={handleLink} className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <select
          value={aaProvider}
          onChange={(e) => setAaProvider(e.target.value)}
          aria-label="AA Provider"
          className="bg-surface-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100"
        >
          <option value="FINVU">Finvu AA</option>
          <option value="SETU">Setu AA</option>
        </select>

        <input
          type="text"
          value={bankName}
          onChange={(e) => setBankName(e.target.value)}
          placeholder="Bank Name (e.g. HDFC Bank)"
          className="bg-surface-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100"
        />

        <input
          type="text"
          value={maskedAccountNumber}
          onChange={(e) => setMaskedAccountNumber(e.target.value)}
          placeholder="Masked A/c (e.g. XX4821)"
          className="bg-surface-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100"
        />

        <input
          type="text"
          value={upiVpa}
          onChange={(e) => setUpiVpa(e.target.value)}
          placeholder="UPI VPA (optional)"
          className="bg-surface-950 border border-slate-800 rounded-xl px-3 py-2 text-xs text-slate-100"
        />

        <button
          type="submit"
          disabled={linkMutation.isPending}
          className="sm:col-span-2 inline-flex items-center justify-center gap-2 px-4 py-2 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-semibold text-xs transition"
        >
          <Link2 className="h-3.5 w-3.5" />
          {linkMutation.isPending ? 'Creating Consent...' : 'Link Bank via AA Consent'}
        </button>
      </form>

      {syncMessage && (
        <div className="rounded-xl bg-emerald-500/10 border border-emerald-500/30 px-3 py-2 text-xs text-emerald-300 flex items-center gap-2">
          <CheckCircle2 className="h-4 w-4 shrink-0" />
          <span>{syncMessage}</span>
        </div>
      )}

      <div className="space-y-3">
        {accounts.length === 0 ? (
          <p className="text-xs text-slate-500 py-6 text-center">
            No AA handles linked yet. Link your first bank account above.
          </p>
        ) : (
          accounts.map((acc) => (
            <div
              key={acc.id}
              className="rounded-xl bg-surface-950/70 border border-slate-800/80 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
            >
              <div className="flex items-start gap-3">
                <div className="h-9 w-9 rounded-xl bg-indigo-500/10 text-indigo-400 flex items-center justify-center shrink-0">
                  <Building2 className="h-4 w-4" />
                </div>
                <div>
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-semibold text-white">{acc.bankName}</span>
                    <span className="text-[11px] font-mono text-slate-400">
                      {acc.maskedAccountNumber}
                    </span>
                    <span className="text-[10px] px-2 py-0.5 rounded-full bg-emerald-500/15 text-emerald-300 border border-emerald-500/30">
                      {acc.aaProvider} · {acc.consentStatus}
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-400 mt-0.5 font-mono">
                    Handle: {acc.consentHandle}
                    {acc.upiVpa ? ` · ${acc.upiVpa}` : ''}
                  </p>
                  <p className="text-[11px] text-slate-500 mt-0.5">
                    {acc.lastSyncedAt
                      ? `Last synced ${formatDateTimeIST(acc.lastSyncedAt)}`
                      : 'Not synced yet'}
                  </p>
                </div>
              </div>

              <button
                type="button"
                disabled={syncMutation.isPending}
                onClick={() => syncMutation.mutate(acc.id)}
                className="inline-flex items-center justify-center gap-1.5 px-3.5 py-2 rounded-xl bg-surface-800 hover:bg-slate-700 text-xs font-semibold text-slate-100 border border-slate-700 transition shrink-0"
              >
                <RefreshCw
                  className={`h-3.5 w-3.5 ${syncMutation.isPending ? 'animate-spin' : ''}`}
                />
                Fetch AA Feed
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  );
};
