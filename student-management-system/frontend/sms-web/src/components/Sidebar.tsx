import { NavLink } from 'react-router-dom';
import { GraduationCap, ShieldCheck, X } from 'lucide-react';
import { useAuth } from '../auth/AuthContext';
import { ROLE_NAV_ITEMS } from '../utils/roleNav';

interface SidebarProps {
  open: boolean;
  onClose: () => void;
}

export function Sidebar({ open, onClose }: SidebarProps) {
  const { user } = useAuth();
  const role = user?.role ?? 'ROLE_STUDENT';
  const navItems = ROLE_NAV_ITEMS[role] ?? [];
  const roleLabel = role.replace('ROLE_', '');

  const content = (
    <div className="flex h-full flex-col bg-slate-900 p-4 text-slate-100">
      <div className="mb-6 flex items-center justify-between px-2 pt-1">
        <div className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-indigo-500 to-violet-600 shadow-md shadow-indigo-500/20">
            <GraduationCap className="h-5 w-5 text-white" />
          </div>
          <div>
            <span className="block text-base font-bold tracking-tight text-white">SMS Portal</span>
            <span className="block text-[11px] font-medium text-slate-400">Academic Suite</span>
          </div>
        </div>
        <button
          type="button"
          onClick={onClose}
          className="rounded-lg p-1.5 text-slate-400 hover:bg-slate-800 hover:text-white lg:hidden"
          aria-label="Close sidebar"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      <div className="mb-3 px-2">
        <span className="text-[11px] font-semibold uppercase tracking-wider text-slate-500">Navigation</span>
      </div>

      <nav className="flex-1 space-y-1">
        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={onClose}
              className={({ isActive }) =>
                `group flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-all ${
                  isActive
                    ? 'bg-indigo-600 text-white shadow-sm shadow-indigo-600/30'
                    : 'text-slate-300 hover:bg-slate-800/80 hover:text-white'
                }`
              }
            >
              <Icon className="h-4 w-4 shrink-0 opacity-85 group-hover:opacity-100" />
              <span className="truncate">{item.label}</span>
            </NavLink>
          );
        })}
      </nav>

      <div className="mt-4 rounded-xl border border-slate-800 bg-slate-800/50 p-3">
        <div className="flex items-center gap-2 text-xs text-slate-300">
          <ShieldCheck className="h-4 w-4 text-indigo-400" />
          <span className="font-medium">Role:</span>
          <span className="rounded-full bg-indigo-500/20 px-2 py-0.5 text-[11px] font-semibold text-indigo-300">
            {roleLabel}
          </span>
        </div>
      </div>
    </div>
  );

  return (
    <>
      {open && (
        <div className="fixed inset-0 z-40 flex lg:hidden">
          <div className="fixed inset-0 bg-slate-950/60 backdrop-blur-sm" onClick={onClose} />
          <aside className="relative z-50 w-64 bg-slate-900 shadow-2xl">{content}</aside>
        </div>
      )}
      <aside className="hidden w-64 shrink-0 bg-slate-900 lg:block">{content}</aside>
    </>
  );
}
