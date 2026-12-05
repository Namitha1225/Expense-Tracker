import React, { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { ActiveTab, Layout } from '../components/Layout';
import { KpiCards } from '../components/KpiCards';
import { SpendingCharts } from '../components/SpendingCharts';
import { TransactionsTable } from '../components/TransactionsTable';
import { SmsSimulatorModal } from '../components/SmsSimulatorModal';
import { BudgetProgressList } from '../components/BudgetProgressList';
import { LinkedAccountsPanel } from '../components/LinkedAccountsPanel';
import { analyticsApi } from '../api/analyticsApi';
import { TransactionFilters, transactionsApi } from '../api/transactionsApi';
import { budgetsApi } from '../api/budgetsApi';
import { accountsApi } from '../api/accountsApi';
import { ExpenseCategory } from '../types';
import { getCurrentMonthKey } from '../utils/format';

export const DashboardPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState<ActiveTab>('overview');
  const [selectedMonth, setSelectedMonth] = useState<string>(getCurrentMonthKey);
  const [isSmsModalOpen, setIsSmsModalOpen] = useState(false);
  const [filters, setFilters] = useState<TransactionFilters>({});

  const queryClient = useQueryClient();

  const summaryQuery = useQuery({
    queryKey: ['analytics', 'summary', selectedMonth],
    queryFn: () => analyticsApi.getSummary(selectedMonth),
  });

  const transactionsQuery = useQuery({
    queryKey: ['transactions', filters],
    queryFn: () => transactionsApi.list(filters),
  });

  const budgetsQuery = useQuery({
    queryKey: ['budgets', selectedMonth],
    queryFn: () => budgetsApi.list(selectedMonth),
  });

  const accountsQuery = useQuery({
    queryKey: ['accounts'],
    queryFn: () => accountsApi.list(),
  });

  const updateCategoryMutation = useMutation({
    mutationFn: ({ id, category }: { id: string; category: ExpenseCategory }) =>
      transactionsApi.updateCategory(id, category),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transactions'] });
      queryClient.invalidateQueries({ queryKey: ['analytics'] });
      queryClient.invalidateQueries({ queryKey: ['budgets'] });
    },
  });

  const deleteTransactionMutation = useMutation({
    mutationFn: (id: string) => transactionsApi.remove(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transactions'] });
      queryClient.invalidateQueries({ queryKey: ['analytics'] });
      queryClient.invalidateQueries({ queryKey: ['budgets'] });
    },
  });

  const emptySummary = {
    month: selectedMonth,
    totalMonthlySpend: 0,
    totalMonthlyIncome: 0,
    totalBudget: 50000,
    remainingBudget: 50000,
    totalUpiSpend: 0,
    highestSpendCategory: null,
    highestSpendCategoryAmount: 0,
    paymentModeRatio: {
      upiAmount: 0,
      bankTransferAmount: 0,
      cardAmount: 0,
      otherAmount: 0,
      upiSharePercent: 0,
      bankTransferSharePercent: 0,
      cardSharePercent: 0,
    },
    categoryBreakdown: [],
    dailyTrend: [],
    monthlyTrend: [],
  };

  return (
    <Layout
      activeTab={activeTab}
      onTabChange={setActiveTab}
      selectedMonth={selectedMonth}
      onMonthChange={setSelectedMonth}
      onOpenSmsModal={() => setIsSmsModalOpen(true)}
    >
      {activeTab === 'overview' && (
        <div className="space-y-6">
          <KpiCards summary={summaryQuery.data ?? emptySummary} />
          <SpendingCharts summary={summaryQuery.data ?? emptySummary} />
          <TransactionsTable
            transactions={transactionsQuery.data ?? []}
            isLoading={transactionsQuery.isLoading}
            filters={filters}
            onFiltersChange={setFilters}
            onCategoryChange={(id, category) => updateCategoryMutation.mutate({ id, category })}
            onDelete={(id) => deleteTransactionMutation.mutate(id)}
            compact
          />
        </div>
      )}

      {activeTab === 'transactions' && (
        <TransactionsTable
          transactions={transactionsQuery.data ?? []}
          isLoading={transactionsQuery.isLoading}
          filters={filters}
          onFiltersChange={setFilters}
          onCategoryChange={(id, category) => updateCategoryMutation.mutate({ id, category })}
          onDelete={(id) => deleteTransactionMutation.mutate(id)}
        />
      )}

      {activeTab === 'budgets' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          <div className="lg:col-span-7">
            <BudgetProgressList budgets={budgetsQuery.data ?? []} selectedMonth={selectedMonth} />
          </div>
          <div className="lg:col-span-5">
            <LinkedAccountsPanel accounts={accountsQuery.data ?? []} />
          </div>
        </div>
      )}

      <SmsSimulatorModal isOpen={isSmsModalOpen} onClose={() => setIsSmsModalOpen(false)} />
    </Layout>
  );
};
