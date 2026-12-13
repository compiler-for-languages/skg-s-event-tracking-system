import { CalendarClock, Ticket } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Badge, { bookingStatusTone } from '../components/Badge';
import ConfirmDialog from '../components/ConfirmDialog';
import EmptyState from '../components/EmptyState';
import Spinner from '../components/Spinner';
import { getApiErrorMessage } from '../services/api';
import bookingService from '../services/bookingService';
import { useToastStore } from '../stores/toastStore';
import type { Booking } from '../types';
import { formatDate, formatTime } from '../utils/format';

export default function MyBookingsPage() {
  const pushToast = useToastStore((state) => state.push);
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [pendingCancel, setPendingCancel] = useState<Booking | null>(null);
  const [cancelling, setCancelling] = useState(false);

  async function loadBookings() {
    setLoading(true);
    try {
      const data = await bookingService.myBookings();
      setBookings(data);
      setError(null);
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadBookings();
  }, []);

  async function handleCancel() {
    if (!pendingCancel) return;
    setCancelling(true);
    try {
      await bookingService.cancelBooking(pendingCancel.id);
      pushToast('success', `Booking ${pendingCancel.bookingReference} cancelled.`);
      setPendingCancel(null);
      await loadBookings();
    } catch (err) {
      pushToast('error', getApiErrorMessage(err));
      setPendingCancel(null);
    } finally {
      setCancelling(false);
    }
  }

  function isCancellable(booking: Booking): boolean {
    return booking.status === 'CONFIRMED' && new Date(booking.eventDate).getTime() > Date.now();
  }

  return (
    <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
      <header>
        <p className="flex items-center gap-2 font-text text-xs uppercase tracking-[0.8px] text-gold">
          <Ticket className="h-4 w-4" aria-hidden="true" /> My bookings
        </p>
        <h1 className="mt-3 font-display text-4xl font-medium tracking-[-0.4px] text-ink">
          Your ticket bookings
        </h1>
        <p className="mt-2 max-w-2xl font-text text-base text-bodytext">
          Review upcoming and past bookings. Tickets can be cancelled until the
          event starts.
        </p>
      </header>

      <section className="mt-8">
        {loading && <Spinner label="Loading your bookings…" />}
        {!loading && error && (
          <div role="alert" className="card border-l-4 border-error px-6 py-4 font-text text-sm text-[#AE2E24]">
            {error}
          </div>
        )}
        {!loading && !error && bookings.length === 0 && (
          <EmptyState
            title="No bookings yet"
            description="You have not booked any tickets yet. Explore the event dashboard to find your next event."
            action={
              <Link to="/" className="btn-primary btn-sm">
                Browse events
              </Link>
            }
          />
        )}
        {!loading && !error && bookings.length > 0 && (
          <div className="space-y-4">
            {bookings.map((booking) => (
              <article key={booking.id} className="card flex flex-col gap-4 p-6 md:flex-row md:items-center md:justify-between">
                <div className="flex-1">
                  <div className="flex flex-wrap items-center gap-3">
                    <span className="font-mono text-xs uppercase tracking-[1.28px] text-brand">
                      {booking.bookingReference}
                    </span>
                    <Badge label={booking.status} tone={bookingStatusTone(booking.status)} />
                  </div>
                  <h2 className="mt-2 font-display text-xl font-bold text-faint">{booking.eventName}</h2>
                  <p className="mt-1 flex flex-wrap items-center gap-x-4 gap-y-1 font-text text-sm text-muted">
                    <span className="inline-flex items-center gap-1.5">
                      <CalendarClock className="h-4 w-4" aria-hidden="true" />
                      {formatDate(booking.eventDate)} · {formatTime(booking.eventTime)}
                    </span>
                    <span>{booking.venue}</span>
                    <span>{booking.tickets} ticket(s)</span>
                  </p>
                </div>
                <div className="flex items-center gap-4">
                  <div className="text-right">
                    <p className="font-display text-xl font-bold text-faint">₹{booking.totalPrice.toFixed(2)}</p>
                    <p className="font-text text-xs text-muted">booked {formatDate(booking.bookingDate)}</p>
                  </div>
                  {isCancellable(booking) ? (
                    <button
                      type="button"
                      onClick={() => setPendingCancel(booking)}
                      className="btn-light btn-sm border-error text-error hover:opacity-80"
                    >
                      Cancel
                    </button>
                  ) : (
                    <Link to={`/events/${booking.eventId}`} className="btn-light btn-sm">
                      View event
                    </Link>
                  )}
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      <ConfirmDialog
        open={pendingCancel !== null}
        title="Cancel booking?"
        message={
          pendingCancel
            ? `Booking ${pendingCancel.bookingReference} for "${pendingCancel.eventName}" will be cancelled and the tickets returned to inventory. This action cannot be undone.`
            : ''
        }
        confirmLabel="Cancel booking"
        destructive
        loading={cancelling}
        onConfirm={() => void handleCancel()}
        onCancel={() => setPendingCancel(null)}
      />
    </div>
  );
}
