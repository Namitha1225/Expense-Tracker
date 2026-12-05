import React from 'react';
import { ArrowDownRight, Wallet, Smartphone, Flame } from 'lucide-react';
import { DashboardSummary } from '../types';
import { CATEGORY_LABELS, formatINR } from '../utils/format';

interface KpiCardsProps {
  summary: DashboardSummary;
}

export const KpiCards: React.FC<KpiCardsProps> = ({ summary }) => {
  const isOverBudget = summary.remainingBudget < 0;
  const highestLabel = summary.highestSpendCategory
    ? CATEGORY_LABELS[summary.highestSpendCategory]
    : 'No Spend Yet';

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
      <div className="rounded-2xl bg-surface-900 border border-slate-800/90 p-5 shadow-sm">
        <div className="flex items-center justify-between">
          <span className="text-xs font-medium uppercase tracking-wider text-slate-400">
            Total Monthly Spend
          </span>
          <span className="h-8 w-8 rounded-lg bg-rose-500/10 text-rose-400 flex items-center justify-center">
            <ArrowDownRight className="h-4 w-4" />
          </span>
        </div>
        <p className="mt-3 text-2xl font-bold text-white tabular-nums">
          {formatINR(summary.totalMonthlySpend)}
        </p>
        <p className="mt-1.5 text-xs text-slate-400 tabular-nums">
          Credits this month:{' '}
          <span className="text-emerald-400 font-medium">{formatINR(summary.totalMonthlyIncome)}</span>
        </p>
      </div>

      <div className="rounded-2xl bg-surface-900 border border-slate-800/90 p-5 shadow-sm">
        <div className="flex items-center justify-between">
          <span className="text-xs font-medium uppercase tracking-wider text-slate-400">
            Remaining Budget
          </span>
          <span
            className={`h-8 w-8 rounded-lg flex items-center justify-center ${
              isOverBudget ? 'bg-rose-500/10 text-rose-400' : 'bg-emerald-500/10 text-emerald-400'
            }`}
          >
            <Wallet className="h-4 w-4" />
          </span>
        </div>
        <p
          className={`mt-3 text-2xl font-bold tabular-nums ${
            isOverBudget ? 'text-rose-400' : 'text-emerald-400'
          }`}
        >
          {formatINR(summary.remainingBudget)}
        </p>
        <p className="mt-1.5 text-xs text-slate-400 tabular-nums">
          Total limit: <span className="text-slate-200 font-medium">{formatINR(summary.totalBudget)}</span>
        </p>
      </div>

      <div className="rounded-2xl bg-surface-900 border border-slate-800/90 p-5 shadow-sm">
        <div className="flex items-center justify-between">
          <span className="text-xs font-medium uppercase tracking-wider text-slate-400">
            Total UPI Spend
          </span>
          <span className="h-8 w-8 rounded-lg bg-indigo-500/10 text-indigo-400 flex items-center justify-center">
            <Smartphone className="h-4 w-4" />
          </span>
        </div>
        <p className="mt-3 text-2xl font-bold text-white tabular-nums">
          {formatINR(summary.totalUpiSpend)}
        </p>
        <p className="mt-1.5 text-xs text-slate-400 tabular-nums">
          <span className="text-indigo-400 font-medium">
            {summary.paymentModeRatio.upiSharePercent.toFixed(1)}%
          </span>{' '}
          of total spend vs{' '}
          <span className="text-slate-300">
            {summary.paymentModeRatio.bankTransferSharePercent.toFixed(1)}%
          </span>{' '}
          NEFT/IMPS
        </p>
      </div>

      <div className="rounded-2xl bg-surface-900 border border-slate-800/90 p-5 shadow-sm">
        <div className="flex items-center justify-between">
          <span className="text-xs font-medium uppercase tracking-wider text-slate-400">
            Highest Spend Category
          </span>
          <span className="h-8 w-8 rounded-lg bg-amber-500/10 text-amber-400 flex items-center justify-center">
            <Flame className="h-4 w-4" />
          </span>
        </div>
        <p className="mt-3 text-xl font-bold text-white truncate">{highestLabel}</p>
        <p className="mt-1.5 text-xs text-slate-400 tabular-nums">
          Spent:{' '}
          <span className="text-amber-400 font-medium">
            {formatINR(summary.highestSpendCategoryAmount)}
          </span>
        </p>
      </div>
    </div>
  );
};
