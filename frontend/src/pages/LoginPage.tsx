import { ArrowRight, CalendarCheck, ShieldCheck, Ticket } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import Brand from '../components/Brand';
import authService from '../services/authService';
import { getApiErrorMessage } from '../services/api';
import { useAuthStore } from '../stores/authStore';
import { useToastStore } from '../stores/toastStore';

const highlights = [
  { icon: Ticket, text: 'Browse and book tickets for upcoming events' },
  { icon: CalendarCheck, text: 'Manage your bookings in one place' },
  { icon: ShieldCheck, text: 'Secure JWT authentication for every session' },
];

export default function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const setAuth = useAuthStore((state) => state.setAuth);
  const pushToast = useToastStore((state) => state.push);

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const from = (location.state as { from?: { pathname: string } } | null)?.from?.pathname;

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const response = await authService.login({ email, password });
      setAuth(response.token, response.user);
      pushToast('success', `Welcome back, ${response.user.fullName}!`);
      navigate(from ?? (response.user.role === 'ADMIN' ? '/admin' : '/'), { replace: true });
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="flex min-h-screen">
      {/* Brand panel — colour blocking instead of imagery */}
      <aside className="hidden w-[45%] flex-col justify-between bg-surface p-12 lg:flex">
        <Brand onDark />
        <div>
          <h1 className="font-display text-5xl font-medium leading-[1.08] tracking-[-0.96px] text-ink">
            Every great event
            <br />
            starts with a seat.
          </h1>
          <p className="mt-6 max-w-md font-text text-lg text-[#EDF3E3]">
            SKG Event Organisers brings event discovery, ticketing and event operations
            together in a single platform.
          </p>
          <ul className="mt-10 space-y-4">
            {highlights.map(({ icon: Icon, text }) => (
              <li key={text} className="flex items-center gap-3 font-text text-base text-ink">
                <span className="flex h-10 w-10 items-center justify-center rounded-full bg-white/15">
                  <Icon className="h-5 w-5 text-gold" aria-hidden="true" />
                </span>
                {text}
              </li>
            ))}
          </ul>
        </div>
        <p className="font-text text-sm text-[#D8E4C5]">
          Created by Shrikanth S Sanagoudar
        </p>
      </aside>

      {/* Form panel */}
      <main className="flex flex-1 items-center justify-center bg-white px-6 py-12">
        <div className="w-full max-w-md">
          <div className="lg:hidden">
            <Brand />
          </div>
          <h2 className="mt-8 font-display text-4xl font-medium tracking-[-0.4px] text-faint lg:mt-0">
            Sign in
          </h2>
          <p className="mt-2 font-text text-base text-muted">
            Access your bookings and event dashboard.
          </p>

          {error && (
            <div role="alert" className="mt-6 rounded-card border-l-4 border-error bg-[#FFEBE6] px-4 py-3 font-text text-sm text-[#AE2E24]">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-8 space-y-5" noValidate>
            <div>
              <label htmlFor="email" className="field-label">Email address</label>
              <input
                id="email"
                type="email"
                autoComplete="email"
                required
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                className="input"
                placeholder="you@example.com"
              />
            </div>
            <div>
              <label htmlFor="password" className="field-label">Password</label>
              <input
                id="password"
                type="password"
                autoComplete="current-password"
                required
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                className="input"
                placeholder="••••••••"
              />
            </div>
            <button type="submit" disabled={submitting} className="btn-primary w-full">
              {submitting ? 'Signing in…' : 'Sign in'}
              {!submitting && <ArrowRight className="h-4 w-4" aria-hidden="true" />}
            </button>
          </form>

          <p className="mt-8 font-text text-sm text-muted">
            New to SKG Event Organisers?{' '}
            <Link to="/register" className="font-medium text-brand hover:underline">
              Create an account
            </Link>
          </p>
        </div>
      </main>
    </div>
  );
}
