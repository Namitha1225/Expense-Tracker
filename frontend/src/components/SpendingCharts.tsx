import React, { useState } from 'react';
import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
  AreaChart,
  Area,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
} from 'recharts';
import { DashboardSummary } from '../types';
import { CATEGORY_COLORS, CATEGORY_LABELS, formatINR } from '../utils/format';

interface SpendingChartsProps {
  summary: DashboardSummary;
}

export const SpendingCharts: React.FC<SpendingChartsProps> = ({ summary }) => {
  const [trendView, setTrendView] = useState<'daily' | 'monthly'>('daily');

  const pieData = summary.categoryBreakdown.map((item) => ({
    name: CATEGORY_LABELS[item.category],
    category: item.category,
    value: item.amount,
    percentage: item.percentage,
    color: CATEGORY_COLORS[item.category],
  }));

  const trendData = trendView === 'daily' ? summary.dailyTrend : summary.monthlyTrend;

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-4">
      {/* Category Donut Chart */}
      <div className="lg:col-span-5 rounded-2xl bg-surface-900 border border-slate-800/90 p-5 flex flex-col">
        <div className="flex items-center justify-between mb-4">
          <div>
            <h3 className="text-sm font-semibold text-white">Category Breakdown</h3>
            <p className="text-xs text-slate-400">Share of monthly debit spend</p>
          </div>
        </div>

        {pieData.length === 0 ? (
          <div className="flex-1 min-h-[260px] flex items-center justify-center text-sm text-slate-500">
            Sync an SMS or AA account to see category breakdown.
          </div>
        ) : (
          <div className="flex-1 flex flex-col sm:flex-row items-center gap-4">
            <div className="w-full sm:w-1/2 h-56">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={pieData}
                    dataKey="value"
                    nameKey="name"
                    cx="50%"
                    cy="50%"
                    innerRadius={52}
                    outerRadius={82}
                    paddingAngle={3}
                    stroke="none"
                  >
                    {pieData.map((entry) => (
                      <Cell key={entry.category} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#0D111C',
                      borderColor: '#1E293B',
                      borderRadius: '12px',
                      fontSize: '12px',
                      color: '#F8FAFC',
                    }}
                    formatter={(value) => [formatINR(Number(value ?? 0)), 'Spent']}
                  />
                </PieChart>
              </ResponsiveContainer>
            </div>

            <div className="w-full sm:w-1/2 space-y-2.5 max-h-56 overflow-y-auto pr-1">
              {pieData.map((item) => (
                <div key={item.category} className="flex items-center justify-between text-xs">
                  <div className="flex items-center gap-2 min-w-0">
                    <span
                      className="h-2.5 w-2.5 rounded-full shrink-0"
                      style={{ backgroundColor: item.color }}
                    />
                    <span className="text-slate-300 truncate">{item.name}</span>
                  </div>
                  <div className="text-right tabular-nums shrink-0 ml-2">
                    <span className="text-white font-semibold">{formatINR(item.value, true)}</span>
                    <span className="text-slate-500 ml-1.5">({item.percentage}%)</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Payment mode ratio strip */}
        <div className="mt-4 pt-4 border-t border-slate-800/80">
          <div className="flex items-center justify-between text-xs text-slate-400 mb-2">
            <span>UPI vs Bank Transfer vs Card</span>
            <span className="tabular-nums text-slate-300">
              UPI {summary.paymentModeRatio.upiSharePercent}% · Bank{' '}
              {summary.paymentModeRatio.bankTransferSharePercent}% · Card{' '}
              {summary.paymentModeRatio.cardSharePercent}%
            </span>
          </div>
          <div className="h-2 rounded-full bg-surface-950 overflow-hidden flex">
            <div
              className="bg-indigo-500 transition-all"
              style={{ width: `${summary.paymentModeRatio.upiSharePercent}%` }}
            />
            <div
              className="bg-emerald-500 transition-all"
              style={{ width: `${summary.paymentModeRatio.bankTransferSharePercent}%` }}
            />
            <div
              className="bg-amber-500 transition-all"
              style={{ width: `${summary.paymentModeRatio.cardSharePercent}%` }}
            />
          </div>
        </div>
      </div>

      {/* Spending Trend Chart */}
      <div className="lg:col-span-7 rounded-2xl bg-surface-900 border border-slate-800/90 p-5 flex flex-col">
        <div className="flex items-center justify-between gap-3 mb-4">
          <div>
            <h3 className="text-sm font-semibold text-white">Spending Trend</h3>
            <p className="text-xs text-slate-400">
              {trendView === 'daily' ? 'Daily cash outflow & credits' : '6-month debit vs credit comparison'}
            </p>
          </div>
          <div className="flex items-center bg-surface-950 p-1 rounded-xl border border-slate-800">
            <button
              type="button"
              onClick={() => setTrendView('daily')}
              className={`px-3 py-1 rounded-lg text-xs font-medium transition ${
                trendView === 'daily' ? 'bg-slate-800 text-white' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              Daily
            </button>
            <button
              type="button"
              onClick={() => setTrendView('monthly')}
              className={`px-3 py-1 rounded-lg text-xs font-medium transition ${
                trendView === 'monthly' ? 'bg-slate-800 text-white' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              6 Months
            </button>
          </div>
        </div>

        <div className="h-64 w-full">
          <ResponsiveContainer width="100%" height="100%">
            {trendView === 'daily' ? (
              <AreaChart data={trendData} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
                <defs>
                  <linearGradient id="debitGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#10B981" stopOpacity={0.35} />
                    <stop offset="95%" stopColor="#10B981" stopOpacity={0.0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" vertical={false} />
                <XAxis
                  dataKey="label"
                  tick={{ fill: '#64748B', fontSize: 11 }}
                  axisLine={false}
                  tickLine={false}
                  minTickGap={24}
                />
                <YAxis
                  tick={{ fill: '#64748B', fontSize: 11 }}
                  axisLine={false}
                  tickLine={false}
                  tickFormatter={(v: number) => `₹${v >= 1000 ? `${(v / 1000).toFixed(0)}k` : v}`}
                />
                <Tooltip
                  contentStyle={{
                    backgroundColor: '#0D111C',
                    borderColor: '#1E293B',
                    borderRadius: '12px',
                    fontSize: '12px',
                  }}
                  formatter={(value, name) => [
                    formatINR(Number(value ?? 0)),
                    name === 'debitAmount' ? 'Spent' : 'Credited',
                  ]}
                />
                <Area
                  type="monotone"
                  dataKey="debitAmount"
                  stroke="#10B981"
                  strokeWidth={2}
                  fill="url(#debitGradient)"
                />
              </AreaChart>
            ) : (
              <BarChart data={trendData} margin={{ top: 8, right: 8, left: 0, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#1E293B" vertical={false} />
                <XAxis
                  dataKey="label"
                  tick={{ fill: '#64748B', fontSize: 11 }}
                  axisLine={false}
                  tickLine={false}
                />
                <YAxis
                  tick={{ fill: '#64748B', fontSize: 11 }}
                  axisLine={false}
                  tickLine={false}
                  tickFormatter={(v: number) => `₹${v >= 1000 ? `${(v / 1000).toFixed(0)}k` : v}`}
                />
                <Tooltip
                  contentStyle={{
                    backgroundColor: '#0D111C',
                    borderColor: '#1E293B',
                    borderRadius: '12px',
                    fontSize: '12px',
                  }}
                  formatter={(value, name) => [
                    formatINR(Number(value ?? 0)),
                    name === 'debitAmount' ? 'Debits' : 'Credits',
                  ]}
                />
                <Bar dataKey="debitAmount" fill="#6366F1" radius={[6, 6, 0, 0]} />
                <Bar dataKey="creditAmount" fill="#10B981" radius={[6, 6, 0, 0]} />
              </BarChart>
            )}
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
};
