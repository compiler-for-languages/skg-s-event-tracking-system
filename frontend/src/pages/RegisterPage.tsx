import { ArrowRight, UserPlus } from 'lucide-react';
import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Brand from '../components/Brand';
import authService from '../services/authService';
import { getApiErrorMessage, getApiFieldErrors } from '../services/api';
import { useToastStore } from '../stores/toastStore';

export default function RegisterPage() {
  const navigate = useNavigate();
  const pushToast = useToastStore((state) => state.push);

  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setFieldErrors({});

    if (password !== confirmPassword) {
      setFieldErrors({ confirmPassword: 'Passwords do not match' });
      return;
    }

    setSubmitting(true);
    try {
      await authService.register({ fullName, email, password });
      pushToast('success', 'Account created. Please sign in.');
      navigate('/login', { replace: true });
    } catch (err) {
      setError(getApiErrorMessage(err));
      setFieldErrors(getApiFieldErrors(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="flex min-h-screen">
      <aside className="hidden w-[45%] flex-col justify-between bg-surface p-12 lg:flex">
        <Brand onDark />
        <div>
          <h1 className="font-display text-5xl font-medium leading-[1.08] tracking-[-0.96px] text-ink">
            Join the front row.
          </h1>
          <p className="mt-6 max-w-md font-text text-lg text-[#EDF3E3]">
            Create an account to book tickets, follow your favourite events and
            manage every booking from one dashboard.
          </p>
        </div>
        <p className="font-text text-sm text-[#D8E4C5]">
          Created by Shrikanth S Sanagoudar
        </p>
      </aside>

      <main className="flex flex-1 items-center justify-center bg-white px-6 py-12">
        <div className="w-full max-w-md">
          <div className="lg:hidden">
            <Brand />
          </div>
          <h2 className="mt-8 font-display text-4xl font-medium tracking-[-0.4px] text-faint lg:mt-0">
            Create your account
          </h2>
          <p className="mt-2 font-text text-base text-muted">
            Already registered?{' '}
            <Link to="/login" className="font-medium text-brand hover:underline">
              Sign in
            </Link>
          </p>

          {error && (
            <div role="alert" className="mt-6 rounded-card border-l-4 border-error bg-[#FFEBE6] px-4 py-3 font-text text-sm text-[#AE2E24]">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-8 space-y-5" noValidate>
            <div>
              <label htmlFor="fullName" className="field-label">Full name</label>
              <input
                id="fullName"
                type="text"
                autoComplete="name"
                required
                value={fullName}
                onChange={(event) => setFullName(event.target.value)}
                className="input"
                placeholder="Your full name"
              />
              {fieldErrors.fullName && (
                <p className="mt-1 font-text text-xs text-error">{fieldErrors.fullName}</p>
              )}
            </div>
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
              {fieldErrors.email && (
                <p className="mt-1 font-text text-xs text-error">{fieldErrors.email}</p>
              )}
            </div>
            <div>
              <label htmlFor="password" className="field-label">Password</label>
              <input
                id="password"
                type="password"
                autoComplete="new-password"
                required
                minLength={8}
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                className="input"
                placeholder="At least 8 characters"
              />
              {fieldErrors.password && (
                <p className="mt-1 font-text text-xs text-error">{fieldErrors.password}</p>
              )}
            </div>
            <div>
              <label htmlFor="confirmPassword" className="field-label">Confirm password</label>
              <input
                id="confirmPassword"
                type="password"
                autoComplete="new-password"
                required
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                className="input"
                placeholder="Repeat your password"
              />
              {fieldErrors.confirmPassword && (
                <p className="mt-1 font-text text-xs text-error">{fieldErrors.confirmPassword}</p>
              )}
            </div>
            <button type="submit" disabled={submitting} className="btn-primary w-full">
              {submitting ? 'Creating account…' : 'Create account'}
              {!submitting && <UserPlus className="h-4 w-4" aria-hidden="true" />}
            </button>
          </form>

          <p className="mt-8 font-text text-xs text-muted">
            By creating an account you agree to use the platform responsibly.
          </p>
        </div>
      </main>
    </div>
  );
}
