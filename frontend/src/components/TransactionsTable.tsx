import React from 'react';
import { Search, Trash2, Filter } from 'lucide-react';
import {
  EXPENSE_CATEGORIES,
  ExpenseCategory,
  PAYMENT_MODES,
  PaymentMode,
  Transaction,
} from '../types';
import { TransactionFilters } from '../api/transactionsApi';
import { CATEGORY_COLORS, CATEGORY_LABELS, formatDateTimeIST, formatINR } from '../utils/format';

interface TransactionsTableProps {
  transactions: Transaction[];
  isLoading: boolean;
  filters: TransactionFilters;
  onFiltersChange: (next: TransactionFilters) => void;
  onCategoryChange: (id: string, category: ExpenseCategory) => void;
  onDelete: (id: string) => void;
  compact?: boolean;
}

const MODE_BADGE_STYLES: Record<PaymentMode, string> = {
  UPI: 'bg-indigo-500/15 text-indigo-300 border-indigo-500/30',
  NEFT: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30',
  IMPS: 'bg-teal-500/15 text-teal-300 border-teal-500/30',
  CARD: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
  ATM: 'bg-rose-500/15 text-rose-300 border-rose-500/30',
  NETBANKING: 'bg-sky-500/15 text-sky-300 border-sky-500/30',
};

export const TransactionsTable: React.FC<TransactionsTableProps> = ({
  transactions,
  isLoading,
  filters,
  onFiltersChange,
  onCategoryChange,
  onDelete,
  compact = false,
}) => {
  const rows = compact ? transactions.slice(0, 6) : transactions;

  return (
    <div className="rounded-2xl bg-surface-900 border border-slate-800/90 overflow-hidden">
      <div className="p-5 border-b border-slate-800/80 flex flex-col lg:flex-row lg:items-center justify-between gap-3">
        <div>
          <h3 className="text-sm font-semibold text-white">
            {compact ? 'Recent Transactions' : 'Transactions Ledger'}
          </h3>
          <p className="text-xs text-slate-400">
            {transactions.length} record{transactions.length === 1 ? '' : 's'} · Inline category editing enabled
          </p>
        </div>

        {!compact && (
          <div className="flex flex-wrap items-center gap-2">
            <div className="relative">
              <Search className="h-3.5 w-3.5 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="Search merchant, VPA, UTR..."
                value={filters.search ?? ''}
                onChange={(e) => onFiltersChange({ ...filters, search: e.target.value })}
                className="pl-8 pr-3 py-1.5 rounded-xl bg-surface-950 border border-slate-800 text-xs text-slate-100 placeholder:text-slate-500 focus:outline-none focus:border-emerald-500/60 w-52"
              />
            </div>

            <div className="flex items-center gap-1.5 bg-surface-950 border border-slate-800 rounded-xl px-2.5 py-1.5">
              <Filter className="h-3.5 w-3.5 text-slate-400" />
              <select
                value={filters.category ?? ''}
                onChange={(e) =>
                  onFiltersChange({
                    ...filters,
                    category: (e.target.value as ExpenseCategory) || '',
                  })
                }
                aria-label="Filter by category"
                className="bg-transparent text-xs text-slate-200 focus:outline-none"
              >
                <option value="" className="bg-surface-900">
                  All Categories
                </option>
                {EXPENSE_CATEGORIES.map((cat) => (
                  <option key={cat} value={cat} className="bg-surface-900">
                    {CATEGORY_LABELS[cat]}
                  </option>
                ))}
              </select>
            </div>

            <select
              value={filters.paymentMode ?? ''}
              onChange={(e) =>
                onFiltersChange({
                  ...filters,
                  paymentMode: (e.target.value as PaymentMode) || '',
                })
              }
              aria-label="Filter by payment mode"
              className="bg-surface-950 border border-slate-800 rounded-xl px-2.5 py-1.5 text-xs text-slate-200 focus:outline-none"
            >
              <option value="" className="bg-surface-900">
                All Modes
              </option>
              {PAYMENT_MODES.map((mode) => (
                <option key={mode} value={mode} className="bg-surface-900">
                  {mode}
                </option>
              ))}
            </select>

            <input
              type="date"
              value={filters.fromDate ?? ''}
              onChange={(e) => onFiltersChange({ ...filters, fromDate: e.target.value })}
              aria-label="From date"
              className="bg-surface-950 border border-slate-800 rounded-xl px-2.5 py-1.5 text-xs text-slate-200 [color-scheme:dark]"
            />
            <input
              type="date"
              value={filters.toDate ?? ''}
              onChange={(e) => onFiltersChange({ ...filters, toDate: e.target.value })}
              aria-label="To date"
              className="bg-surface-950 border border-slate-800 rounded-xl px-2.5 py-1.5 text-xs text-slate-200 [color-scheme:dark]"
            />
          </div>
        )}
      </div>

      <div className="overflow-x-auto">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="border-b border-slate-800/80 text-[11px] uppercase tracking-wider text-slate-400 bg-surface-950/40">
              <th className="py-3 px-4 font-medium">Merchant / VPA</th>
              <th className="py-3 px-4 font-medium">Mode &amp; UTR</th>
              <th className="py-3 px-4 font-medium">Category</th>
              <th className="py-3 px-4 font-medium">Timestamp (IST)</th>
              <th className="py-3 px-4 font-medium text-right">Amount</th>
              {!compact && <th className="py-3 px-4 font-medium text-right">Action</th>}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-800/60 text-sm">
            {isLoading ? (
              <tr>
                <td colSpan={compact ? 5 : 6} className="py-10 text-center text-slate-400 text-xs">
                  Loading transactions...
                </td>
              </tr>
            ) : rows.length === 0 ? (
              <tr>
                <td colSpan={compact ? 5 : 6} className="py-10 text-center text-slate-500 text-xs">
                  No transactions match your filters. Use &ldquo;SMS Sync&rdquo; or link an AA account to ingest transactions.
                </td>
              </tr>
            ) : (
              rows.map((tx) => (
                <tr key={tx.id} className="hover:bg-surface-850/50 transition">
                  <td className="py-3.5 px-4">
                    <div className="font-medium text-slate-100">{tx.merchantName}</div>
                    <div className="text-xs text-slate-400 flex items-center gap-2 mt-0.5">
                      {tx.upiVpa && <span>{tx.upiVpa}</span>}
                      {tx.accountMask && <span className="text-slate-500">A/c {tx.accountMask}</span>}
                      <span className="text-[10px] uppercase px-1.5 py-0.5 rounded bg-slate-800 text-slate-400">
                        {tx.syncSource === 'ACCOUNT_AGGREGATOR' ? 'AA' : tx.syncSource}
                      </span>
                    </div>
                  </td>

                  <td className="py-3.5 px-4">
                    <span
                      className={`inline-flex items-center px-2 py-0.5 rounded-md text-[11px] font-semibold border ${
                        MODE_BADGE_STYLES[tx.paymentMode]
                      }`}
                    >
                      {tx.paymentMode}
                    </span>
                    {tx.utrNumber && (
                      <div className="text-[11px] text-slate-500 mt-1 font-mono">
                        UTR {tx.utrNumber}
                      </div>
                    )}
                  </td>

                  <td className="py-3.5 px-4">
                    <div className="inline-flex items-center gap-1.5">
                      <span
                        className="h-2 w-2 rounded-full shrink-0"
                        style={{ backgroundColor: CATEGORY_COLORS[tx.category] }}
                      />
                      <select
                        value={tx.category}
                        onChange={(e) => onCategoryChange(tx.id, e.target.value as ExpenseCategory)}
                        aria-label={`Category for ${tx.merchantName}`}
                        className="bg-surface-950 border border-slate-800 rounded-lg px-2 py-1 text-xs text-slate-200 focus:outline-none focus:border-emerald-500/60"
                      >
                        {EXPENSE_CATEGORIES.map((cat) => (
                          <option key={cat} value={cat} className="bg-surface-900">
                            {CATEGORY_LABELS[cat]}
                          </option>
                        ))}
                      </select>
                    </div>
                  </td>

                  <td className="py-3.5 px-4 text-xs text-slate-400 whitespace-nowrap">
                    {formatDateTimeIST(tx.transactionTime)}
                  </td>

                  <td
                    className={`py-3.5 px-4 text-right font-semibold tabular-nums whitespace-nowrap ${
                      tx.type === 'CREDIT' ? 'text-emerald-400' : 'text-slate-100'
                    }`}
                  >
                    {tx.type === 'CREDIT' ? '+' : '-'}
                    {formatINR(tx.amount)}
                  </td>

                  {!compact && (
                    <td className="py-3.5 px-4 text-right">
                      <button
                        type="button"
                        onClick={() => onDelete(tx.id)}
                        title="Delete transaction"
                        className="p-1.5 rounded-lg text-slate-500 hover:text-rose-400 hover:bg-rose-500/10 transition"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </td>
                  )}
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
