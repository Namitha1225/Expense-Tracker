import React, { useState } from 'react';
import { AlertTriangle, CheckCircle2, PlusCircle } from 'lucide-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { BudgetStatus, EXPENSE_CATEGORIES, ExpenseCategory } from '../types';
import { budgetsApi } from '../api/budgetsApi';
import { CATEGORY_LABELS, formatINR } from '../utils/format';

interface BudgetProgressListProps {
  budgets: BudgetStatus[];
  selectedMonth: string;
}

export const BudgetProgressList: React.FC<BudgetProgressListProps> = ({
  budgets,
  selectedMonth,
}) => {
  const [category, setCategory] = useState<ExpenseCategory>('FOOD');
  const [limitInput, setLimitInput] = useState('10000');
  const queryClient = useQueryClient();

  const upsertMutation = useMutation({
    mutationFn: () =>
      budgetsApi.upsert({
        category,
        budgetMonth: selectedMonth,
        monthlyLimit: Number(limitInput),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['budgets'] });
      queryClient.invalidateQueries({ queryKey: ['analytics'] });
    },
  });

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!Number(limitInput) || Number(limitInput) < 100) return;
    upsertMutation.mutate();
  };

  return (
    <div className="rounded-2xl bg-surface-900 border border-slate-800/90 p-5 space-y-5">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h3 className="text-sm font-semibold text-white">Monthly Category Budgets</h3>
          <p className="text-xs text-slate-400">
            Amber alert at 80% consumption · Red alert at 100%+
          </p>
        </div>

        <form onSubmit={handleSave} className="flex flex-wrap items-center gap-2">
          <select
            value={category}
            onChange={(e) => setCategory(e.target.value as ExpenseCategory)}
            aria-label="Budget category"
            className="bg-surface-950 border border-slate-800 rounded-xl px-2.5 py-1.5 text-xs text-slate-200 focus:outline-none"
          >
            {EXPENSE_CATEGORIES.filter((c) => c !== 'INCOME').map((cat) => (
              <option key={cat} value={cat} className="bg-surface-900">
                {CATEGORY_LABELS[cat]}
              </option>
            ))}
          </select>

          <input
            type="number"
            min={100}
            step={100}
            value={limitInput}
            onChange={(e) => setLimitInput(e.target.value)}
            aria-label="Monthly budget limit in INR"
            className="w-28 bg-surface-950 border border-slate-800 rounded-xl px-2.5 py-1.5 text-xs text-slate-100 tabular-nums focus:outline-none focus:border-emerald-500/60"
          />

          <button
            type="submit"
            disabled={upsertMutation.isPending}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-indigo-500 hover:bg-indigo-400 text-white text-xs font-semibold transition"
          >
            <PlusCircle className="h-3.5 w-3.5" />
            Save Limit
          </button>
        </form>
      </div>

      <div className="space-y-4">
        {budgets.length === 0 ? (
          <p className="text-xs text-slate-500 py-6 text-center">
            No budgets configured for {selectedMonth}. Set a category limit above.
          </p>
        ) : (
          budgets.map((b) => {
            const widthPct = Math.min(b.utilizationPercent, 100);
            const barColor =
              b.alertLevel === 'EXCEEDED'
                ? 'bg-rose-500'
                : b.alertLevel === 'WARNING'
                ? 'bg-amber-400'
                : 'bg-emerald-500';

            const badgeStyle =
              b.alertLevel === 'EXCEEDED'
                ? 'bg-rose-500/15 text-rose-300 border-rose-500/30'
                : b.alertLevel === 'WARNING'
                ? 'bg-amber-500/15 text-amber-300 border-amber-500/30'
                : 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30';

            return (
              <div key={b.id} className="rounded-xl bg-surface-950/70 border border-slate-800/80 p-4">
                <div className="flex items-center justify-between gap-2 mb-2">
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-medium text-white">
                      {CATEGORY_LABELS[b.category]}
                    </span>
                    <span
                      className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold border ${badgeStyle}`}
                    >
                      {b.alertLevel === 'SAFE' ? (
                        <CheckCircle2 className="h-3 w-3" />
                      ) : (
                        <AlertTriangle className="h-3 w-3" />
                      )}
                      {b.alertLevel === 'EXCEEDED'
                        ? '100% Exceeded'
                        : b.alertLevel === 'WARNING'
                        ? '80%+ Warning'
                        : 'On Track'}
                    </span>
                  </div>

                  <div className="text-xs tabular-nums text-slate-300">
                    <span className="font-semibold text-white">{formatINR(b.spentAmount)}</span>{' '}
                    <span className="text-slate-500">/ {formatINR(b.monthlyLimit)}</span>
                    <span className="ml-2 text-slate-400">({b.utilizationPercent.toFixed(0)}%)</span>
                  </div>
                </div>

                <div className="h-2.5 w-full rounded-full bg-slate-800 overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all duration-300 ${barColor}`}
                    style={{ width: `${widthPct}%` }}
                  />
                </div>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
};
