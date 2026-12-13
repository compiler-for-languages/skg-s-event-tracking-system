import { LayoutDashboard, LogOut, Menu, Search, Ticket, X } from 'lucide-react';
import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../stores/authStore';
import { useToastStore } from '../stores/toastStore';
import Brand from './Brand';

export default function Navbar() {
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const logout = useAuthStore((state) => state.logout);
  const pushToast = useToastStore((state) => state.push);
  const [open, setOpen] = useState(false);

  const linkClass = ({ isActive }: { isActive: boolean }) =>
    `flex items-center gap-2 rounded-full px-4 py-2 font-text text-sm font-medium transition-colors ${
      isActive ? 'bg-[#E9F2FF] text-brand' : 'text-faint hover:bg-[#F1F2F4]'
    }`;

  function handleLogout() {
    logout();
    pushToast('info', 'You have been signed out.');
    navigate('/login', { replace: true });
  }

  return (
    <header className="sticky top-0 z-[999] border-b border-hairline bg-white">
      <div className="mx-auto flex h-[68px] max-w-[1200px] items-center justify-between px-6 lg:px-10">
        <Brand />

        <nav className="hidden items-center gap-1 md:flex" aria-label="Primary">
          <NavLink to="/" end className={linkClass}>
            <LayoutDashboard className="h-4 w-4" aria-hidden="true" /> Events
          </NavLink>
          <NavLink to="/search" className={linkClass}>
            <Search className="h-4 w-4" aria-hidden="true" /> Search
          </NavLink>
          {user?.role === 'CUSTOMER' && (
            <NavLink to="/my-bookings" className={linkClass}>
              <Ticket className="h-4 w-4" aria-hidden="true" /> My Bookings
            </NavLink>
          )}
          {user?.role === 'ADMIN' && (
            <NavLink to="/admin" className={linkClass}>
              <LayoutDashboard className="h-4 w-4" aria-hidden="true" /> Admin
            </NavLink>
          )}
        </nav>

        <div className="hidden items-center gap-3 md:flex">
          <span className="font-text text-sm text-muted">
            {user?.fullName}
            <span className="ml-2 rounded-full bg-[#F1F2F4] px-2 py-0.5 text-xs font-medium text-faint">
              {user?.role}
            </span>
          </span>
          <button type="button" onClick={handleLogout} className="btn-light btn-sm">
            <LogOut className="h-4 w-4" aria-hidden="true" /> Logout
          </button>
        </div>

        <button
          type="button"
          className="flex h-11 w-11 items-center justify-center rounded-full border border-hairline text-faint md:hidden"
          onClick={() => setOpen((value) => !value)}
          aria-label={open ? 'Close menu' : 'Open menu'}
          aria-expanded={open}
        >
          {open ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
        </button>
      </div>

      {open && (
        <nav className="space-y-1 border-t border-hairline bg-white px-6 py-4 md:hidden" aria-label="Mobile">
          <NavLink to="/" end className={linkClass} onClick={() => setOpen(false)}>
            <LayoutDashboard className="h-4 w-4" aria-hidden="true" /> Events
          </NavLink>
          <NavLink to="/search" className={linkClass} onClick={() => setOpen(false)}>
            <Search className="h-4 w-4" aria-hidden="true" /> Search
          </NavLink>
          {user?.role === 'CUSTOMER' && (
            <NavLink to="/my-bookings" className={linkClass} onClick={() => setOpen(false)}>
              <Ticket className="h-4 w-4" aria-hidden="true" /> My Bookings
            </NavLink>
          )}
          {user?.role === 'ADMIN' && (
            <NavLink to="/admin" className={linkClass} onClick={() => setOpen(false)}>
              <LayoutDashboard className="h-4 w-4" aria-hidden="true" /> Admin
            </NavLink>
          )}
          <button type="button" onClick={handleLogout} className="btn-light btn-sm w-full">
            <LogOut className="h-4 w-4" aria-hidden="true" /> Logout ({user?.fullName})
          </button>
        </nav>
      )}
    </header>
  );
}
