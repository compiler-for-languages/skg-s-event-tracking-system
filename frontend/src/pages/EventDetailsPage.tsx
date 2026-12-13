import { ArrowLeft, Clock, MapPin, Ticket, Users } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Badge, { eventStatusTone } from '../components/Badge';
import ConfirmDialog from '../components/ConfirmDialog';
import Spinner from '../components/Spinner';
import { getApiErrorMessage } from '../services/api';
import bookingService from '../services/bookingService';
import eventService from '../services/eventService';
import { useAuthStore } from '../stores/authStore';
import { useToastStore } from '../stores/toastStore';
import type { Event } from '../types';
import { formatDate, formatTime, titleCase } from '../utils/format';

export default function EventDetailsPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const user = useAuthStore((state) => state.user);
  const pushToast = useToastStore((state) => state.push);

  const [event, setEvent] = useState<Event | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [tickets, setTickets] = useState(1);
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [booking, setBooking] = useState(false);

  useEffect(() => {
    if (!id) return;
    let active = true;
    eventService
      .getEvent(Number(id))
      .then((data) => {
        if (active) {
          setEvent(data);
          setError(null);
        }
      })
      .catch((err) => {
        if (active) setError(getApiErrorMessage(err));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [id]);

  const maxTickets = event ? Math.min(event.availableSeats, 10) : 1;
  const totalPrice = useMemo(
    () => (event ? event.ticketPrice * tickets : 0),
    [event, tickets],
  );

  const canBook =
    event !== null &&
    user?.role === 'CUSTOMER' &&
    event.status === 'UPCOMING' &&
    event.availableSeats > 0;

  async function handleConfirmBooking() {
    if (!event) return;
    setBooking(true);
    try {
      const created = await bookingService.bookTickets(event.id, tickets);
      pushToast('success', `Booking ${created.bookingReference} confirmed!`);
      setConfirmOpen(false);
      navigate('/my-bookings');
    } catch (err) {
      pushToast('error', getApiErrorMessage(err));
      setConfirmOpen(false);
      // Refresh availability after a failed attempt (e.g. lost seat race).
      const fresh = await eventService.getEvent(event.id).catch(() => null);
      if (fresh) setEvent(fresh);
    } finally {
      setBooking(false);
    }
  }

  if (loading) return <Spinner label="Loading event…" />;

  if (error || !event) {
    return (
      <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
        <div role="alert" className="card border-l-4 border-error px-6 py-4 font-text text-sm text-[#AE2E24]">
          {error ?? 'Event not found.'}
        </div>
        <Link to="/" className="btn-light mt-6">
          <ArrowLeft className="h-4 w-4" aria-hidden="true" /> Back to events
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
      <Link to="/" className="inline-flex items-center gap-2 font-text text-sm text-bodytext hover:text-ink">
        <ArrowLeft className="h-4 w-4" aria-hidden="true" /> Back to events
      </Link>

      <div className="mt-6 grid grid-cols-1 gap-8 lg:grid-cols-3">
        {/* Event information */}
        <article className="card p-8 lg:col-span-2">
          <div className="flex flex-wrap items-center gap-3">
            <span className="chip bg-surface text-ink">{event.category}</span>
            <Badge label={event.status} tone={eventStatusTone(event.status)} />
            <span className="font-mono text-xs uppercase tracking-[1.28px] text-brand">{event.eventCode}</span>
          </div>

          <h1 className="mt-4 font-display text-4xl font-medium tracking-[-0.4px] text-faint">
            {event.name}
          </h1>

          <dl className="mt-6 grid grid-cols-1 gap-4 font-text text-sm text-muted sm:grid-cols-3">
            <div className="flex items-center gap-2">
              <Clock className="h-5 w-5 text-bodytext" aria-hidden="true" />
              <dd>
                {formatDate(event.eventDate)}
                <br />
                {formatTime(event.eventTime)}
              </dd>
            </div>
            <div className="flex items-center gap-2">
              <MapPin className="h-5 w-5 text-bodytext" aria-hidden="true" />
              <dd>{event.venue}</dd>
            </div>
            <div className="flex items-center gap-2">
              <Users className="h-5 w-5 text-bodytext" aria-hidden="true" />
              <dd>
                {event.availableSeats} / {event.totalSeats} seats available
              </dd>
            </div>
          </dl>

          {event.description && (
            <div className="mt-8 border-t border-hairline pt-6">
              <h2 className="font-display text-xl font-bold text-faint">About this event</h2>
              <p className="mt-3 whitespace-pre-line font-text text-base leading-relaxed text-muted">
                {event.description}
              </p>
            </div>
          )}
        </article>

        {/* Booking widget — olive surface for colour blocking */}
        <aside className="h-fit rounded-card bg-surface p-8 text-ink">
          <p className="font-text text-xs uppercase tracking-[0.8px] text-[#D8E4C5]">Ticket price</p>
          <p className="mt-1 font-display text-4xl font-bold">₹{event.ticketPrice.toFixed(2)}</p>
          <p className="mt-1 font-text text-sm text-[#EDF3E3]">per ticket, inclusive of taxes</p>

          <div className="mt-6 space-y-2 border-t border-white/20 pt-6 font-text text-sm text-[#EDF3E3]">
            <div className="flex justify-between">
              <span>Status</span>
              <span className="font-medium text-ink">{titleCase(event.status)}</span>
            </div>
            <div className="flex justify-between">
              <span>Seats left</span>
              <span className="font-medium text-ink">{event.availableSeats}</span>
            </div>
          </div>

          {canBook ? (
            <div className="mt-6 border-t border-white/20 pt-6">
              <label htmlFor="ticket-count" className="mb-2 block font-text text-sm text-[#EDF3E3]">
                Number of tickets
              </label>
              <div className="flex items-center gap-3">
                <button
                  type="button"
                  className="flex h-11 w-11 items-center justify-center rounded-full bg-white/15 text-ink disabled:opacity-40"
                  onClick={() => setTickets((value) => Math.max(1, value - 1))}
                  disabled={tickets <= 1}
                  aria-label="Decrease ticket count"
                >
                  −
                </button>
                <input
                  id="ticket-count"
                  type="number"
                  min={1}
                  max={maxTickets}
                  value={tickets}
                  onChange={(event) =>
                    setTickets(Math.max(1, Math.min(maxTickets, Number(event.target.value) || 1)))
                  }
                  className="h-11 w-20 rounded-card border border-white/30 bg-white/10 text-center font-text text-lg text-ink focus:border-2 focus:border-white focus:outline-none"
                />
                <button
                  type="button"
                  className="flex h-11 w-11 items-center justify-center rounded-full bg-white/15 text-ink disabled:opacity-40"
                  onClick={() => setTickets((value) => Math.min(maxTickets, value + 1))}
                  disabled={tickets >= maxTickets}
                  aria-label="Increase ticket count"
                >
                  +
                </button>
              </div>

              <div className="mt-6 flex items-center justify-between border-t border-white/20 pt-4">
                <span className="font-text text-sm text-[#EDF3E3]">Total</span>
                <span className="font-display text-2xl font-bold">₹{totalPrice.toFixed(2)}</span>
              </div>

              <button
                type="button"
                onClick={() => setConfirmOpen(true)}
                className="mt-4 w-full rounded-full bg-gold px-6 py-3 font-text text-base font-medium text-faint transition-opacity hover:opacity-90"
              >
                <span className="inline-flex items-center justify-center gap-2">
                  <Ticket className="h-4 w-4" aria-hidden="true" /> Book tickets
                </span>
              </button>
            </div>
          ) : (
            <div className="mt-6 border-t border-white/20 pt-6">
              <p className="font-text text-sm text-[#EDF3E3]">
                {user?.role === 'ADMIN'
                  ? 'Administrator accounts cannot book tickets. Use a customer account to book.'
                  : event.status === 'PAST'
                    ? 'This event has already taken place and is no longer bookable.'
                    : event.status === 'SOLD_OUT'
                      ? 'This event is sold out. Check back later for returned tickets.'
                      : 'Loading booking options…'}
              </p>
            </div>
          )}
        </aside>
      </div>

      <ConfirmDialog
        open={confirmOpen}
        title="Confirm booking"
        message={`You are about to book ${tickets} ticket(s) for "${event.name}" at a total of ₹${totalPrice.toFixed(2)}.`}
        confirmLabel="Confirm booking"
        loading={booking}
        onConfirm={() => void handleConfirmBooking()}
        onCancel={() => setConfirmOpen(false)}
      />
    </div>
  );
}
