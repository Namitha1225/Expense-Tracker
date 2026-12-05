import React, { useState } from 'react';
import { X, Sparkles, CheckCircle2, AlertTriangle } from 'lucide-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { transactionsApi } from '../api/transactionsApi';
import { extractErrorMessage } from '../api/client';
import { SyncResult } from '../types';
import { CATEGORY_LABELS, formatINR } from '../utils/format';

interface SmsSimulatorModalProps {
  isOpen: boolean;
  onClose: () => void;
}

const SAMPLE_SMS_LIST = [
  {
    label: 'HDFC UPI · Zomato',
    text: 'Debited INR 450.00 from A/c XX1234 via UPI to Zomato Ref No 412345678901',
  },
  {
    label: 'ICICI VPA · Swiggy',
    text: 'Rs.1,250.50 debited from a/c **5678 on 04-12-26 to VPA swiggy@axisbank (UPI Ref No 633912345678).',
  },
  {
    label: 'Kotak Card · Uber',
    text: 'INR 680.00 spent on Kotak Bank Card XX8821 at Uber India on 2026-12-04 18:30:00.',
  },
  {
    label: 'SBI NEFT · Salary Credit',
    text: 'Dear Customer, Acct XX9012 is credited with Rs 75,000.00 on 01-12-2026 from ACME TECH PVT LTD via NEFT UTR SBIN0001928374.',
  },
];

export const SmsSimulatorModal: React.FC<SmsSimulatorModalProps> = ({ isOpen, onClose }) => {
  const [smsText, setSmsText] = useState(SAMPLE_SMS_LIST[0].text);
  const [lastResult, setLastResult] = useState<SyncResult | null>(null);
  const queryClient = useQueryClient();

  const mutation = useMutation({
    mutationFn: (rawSms: string) => transactionsApi.parseSms(rawSms),
    onSuccess: (data) => {
      setLastResult(data);
      queryClient.invalidateQueries({ queryKey: ['analytics'] });
      queryClient.invalidateQueries({ queryKey: ['transactions'] });
      queryClient.invalidateQueries({ queryKey: ['budgets'] });
    },
  });

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!smsText.trim()) return;
    mutation.mutate(smsText);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm">
      <div className="w-full max-w-xl rounded-2xl bg-surface-900 border border-slate-800 shadow-2xl overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-800 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="h-8 w-8 rounded-xl bg-emerald-500/15 text-emerald-400 flex items-center justify-center">
              <Sparkles className="h-4 w-4" />
            </div>
            <div>
              <h2 className="text-sm font-semibold text-white">Live Indian Bank / UPI SMS Sync</h2>
              <p className="text-xs text-slate-400">
                Parses amount, VPA, UTR deduplication &amp; auto-category in real time
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-1.5 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          <div>
            <span className="text-xs font-medium text-slate-400 block mb-2">Quick-fill templates</span>
            <div className="flex flex-wrap gap-2">
              {SAMPLE_SMS_LIST.map((sample) => (
                <button
                  key={sample.label}
                  type="button"
                  onClick={() => {
                    setSmsText(sample.text);
                    setLastResult(null);
                  }}
                  className="px-2.5 py-1 rounded-lg bg-surface-950 border border-slate-800 hover:border-emerald-500/50 text-xs text-slate-300 transition"
                >
                  {sample.label}
                </button>
              ))}
            </div>
          </div>

          <div>
            <label htmlFor="sms-input" className="text-xs font-medium text-slate-300 block mb-1.5">
              Raw Bank / UPI SMS Alert
            </label>
            <textarea
              id="sms-input"
              rows={4}
              value={smsText}
              onChange={(e) => setSmsText(e.target.value)}
              placeholder="Paste any Indian bank debit/credit or UPI alert SMS..."
              className="w-full rounded-xl bg-surface-950 border border-slate-800 p-3 text-sm text-slate-100 placeholder:text-slate-600 focus:outline-none focus:border-emerald-500/60"
            />
          </div>

          {mutation.isError && (
            <div className="rounded-xl bg-rose-500/10 border border-rose-500/30 p-3 text-xs text-rose-300 flex items-start gap-2">
              <AlertTriangle className="h-4 w-4 shrink-0 mt-0.5" />
              <span>{extractErrorMessage(mutation.error)}</span>
            </div>
          )}

          {lastResult && (
            <div
              className={`rounded-xl border p-3.5 text-xs ${
                lastResult.deduplicatedCount > 0
                  ? 'bg-amber-500/10 border-amber-500/30 text-amber-200'
                  : 'bg-emerald-500/10 border-emerald-500/30 text-emerald-200'
              }`}
            >
              <div className="flex items-center gap-2 font-semibold">
                {lastResult.deduplicatedCount > 0 ? (
                  <AlertTriangle className="h-4 w-4 text-amber-400" />
                ) : (
                  <CheckCircle2 className="h-4 w-4 text-emerald-400" />
                )}
                <span>{lastResult.message}</span>
              </div>
              {lastResult.transactions[0] && (
                <div className="mt-2 grid grid-cols-2 gap-2 text-[11px] text-slate-300">
                  <div>
                    Merchant: <strong className="text-white">{lastResult.transactions[0].merchantName}</strong>
                  </div>
                  <div>
                    Amount:{' '}
                    <strong className="text-white tabular-nums">
                      {formatINR(lastResult.transactions[0].amount)}
                    </strong>
                  </div>
                  <div>
                    Category:{' '}
                    <strong className="text-white">
                      {CATEGORY_LABELS[lastResult.transactions[0].category]}
                    </strong>
                  </div>
                  <div>
                    UTR:{' '}
                    <strong className="text-white font-mono">
                      {lastResult.transactions[0].utrNumber || 'N/A'}
                    </strong>
                  </div>
                </div>
              )}
            </div>
          )}

          <div className="flex items-center justify-end gap-3 pt-2">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 rounded-xl border border-slate-800 text-xs font-medium text-slate-300 hover:bg-slate-800 transition"
            >
              Close
            </button>
            <button
              type="submit"
              disabled={mutation.isPending}
              className="px-5 py-2 rounded-xl bg-emerald-500 hover:bg-emerald-400 disabled:opacity-50 text-slate-950 font-semibold text-xs transition"
            >
              {mutation.isPending ? 'Parsing & Syncing...' : 'Sync Transaction'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
