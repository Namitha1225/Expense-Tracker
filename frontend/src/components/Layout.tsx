import React from 'react';
import {
  LayoutDashboard,
  ListOrdered,
  Wallet,
  MessageSquarePlus,
  LogOut,
  IndianRupee,
  Calendar,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export type ActiveTab = 'overview' | 'transactions' | 'budgets';

interface LayoutProps {
  activeTab: ActiveTab;
  onTabChange: (tab: ActiveTab) => void;
  selectedMonth: string;
  onMonthChange: (month: string) => void;
  onOpenSmsModal: () => void;
  children: React.ReactNode;
}

const NAV_ITEMS: { id: ActiveTab; label: string; icon: React.ComponentType<{ className?: string }> }[] = [
  { id: 'overview', label: 'Overview', icon: LayoutDashboard },
  { id: 'transactions', label: 'Transactions', icon: ListOrdered },
  { id: 'budgets', label: 'Budgets & AA Sync', icon: Wallet },
];

export const Layout: React.FC<LayoutProps> = ({
  activeTab,
  onTabChange,
  selectedMonth,
  onMonthChange,
  onOpenSmsModal,
  children,
}) => {
  const { user, logout } = useAuth();

  return (
    <div className="min-h-screen bg-surface-950 text-slate-100 flex flex-col">
      <header className="sticky top-0 z-30 border-b border-slate-800/80 bg-surface-900/90 backdrop-blur-md">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 h-16 flex items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="h-9 w-9 rounded-xl bg-gradient-to-br from-emerald-400 to-teal-600 flex items-center justify-center shadow-lg shadow-emerald-500/20">
              <IndianRupee className="h-5 w-5 text-slate-950 stroke-[2.5]" />
            </div>
            <div>
              <span className="font-bold tracking-tight text-lg text-white">FinPulse</span>
              <span className="hidden sm:inline-block ml-2 text-[11px] font-medium px-2 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">
                UPI &amp; AA Ready
              </span>
            </div>
          </div>

          <nav className="hidden md:flex items-center gap-1 bg-surface-950/80 p-1 rounded-xl border border-slate-800">
            {NAV_ITEMS.map(({ id, label, icon: Icon }) => {
              const isActive = activeTab === id;
              return (
                <button
                  key={id}
                  type="button"
                  onClick={() => onTabChange(id)}
                  className={`flex items-center gap-2 px-3.5 py-1.5 rounded-lg text-sm font-medium transition ${
                    isActive
                      ? 'bg-slate-800 text-white shadow-sm'
                      : 'text-slate-400 hover:text-slate-200'
                  }`}
                >
                  <Icon className="h-4 w-4" />
                  {label}
                </button>
              );
            })}
          </nav>

          <div className="flex items-center gap-2.5">
            <div className="hidden sm:flex items-center gap-1.5 bg-surface-950 border border-slate-800 rounded-xl px-2.5 py-1.5">
              <Calendar className="h-3.5 w-3.5 text-slate-400" />
              <input
                type="month"
                value={selectedMonth}
                onChange={(e) => onMonthChange(e.target.value)}
                aria-label="Select month"
                className="bg-transparent text-xs font-medium text-slate-200 focus:outline-none [color-scheme:dark]"
              />
            </div>

            <button
              type="button"
              onClick={onOpenSmsModal}
              className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-semibold text-xs sm:text-sm transition shadow-lg shadow-emerald-500/20"
            >
              <MessageSquarePlus className="h-4 w-4" />
              <span>SMS Sync</span>
            </button>

            <div className="hidden lg:flex items-center gap-2 pl-2 border-l border-slate-800">
              <div className="text-right">
                <p className="text-xs font-semibold text-slate-200 leading-tight">{user?.fullName}</p>
                <p className="text-[11px] text-slate-400 leading-tight">{user?.email}</p>
              </div>
            </div>

            <button
              type="button"
              onClick={logout}
              title="Sign out"
              className="p-2 rounded-xl border border-slate-800 bg-surface-950 text-slate-400 hover:text-rose-400 hover:border-rose-500/40 transition"
            >
              <LogOut className="h-4 w-4" />
            </button>
          </div>
        </div>

        {/* Mobile navigation bar */}
        <div className="md:hidden border-t border-slate-800/80 px-4 py-2 flex items-center justify-between gap-2 overflow-x-auto">
          <div className="flex items-center gap-1">
            {NAV_ITEMS.map(({ id, label, icon: Icon }) => (
              <button
                key={id}
                type="button"
                onClick={() => onTabChange(id)}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap ${
                  activeTab === id ? 'bg-slate-800 text-white' : 'text-slate-400'
                }`}
              >
                <Icon className="h-3.5 w-3.5" />
                {label}
              </button>
            ))}
          </div>
          <input
            type="month"
            value={selectedMonth}
            onChange={(e) => onMonthChange(e.target.value)}
            aria-label="Select month mobile"
            className="bg-surface-950 border border-slate-800 rounded-lg px-2 py-1 text-xs text-slate-200 [color-scheme:dark]"
          />
        </div>
      </header>

      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 py-6">{children}</main>
    </div>
  );
};
