import { CalendarDays, CalendarPlus, Pencil, PlusCircle, Ticket, Trash2, Users, UsersRound } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Badge, { eventStatusTone } from '../components/Badge';
import ConfirmDialog from '../components/ConfirmDialog';
import EmptyState from '../components/EmptyState';
import Spinner from '../components/Spinner';
import StatCard from '../components/StatCard';
import { getApiErrorMessage } from '../services/api';
import eventService from '../services/eventService';
import { useToastStore } from '../stores/toastStore';
import type { Event } from '../types';
import { formatDate, formatTime } from '../utils/format';

export default function AdminDashboardPage() {
  const navigate = useNavigate();
  const pushToast = useToastStore((state) => state.push);
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [pendingDelete, setPendingDelete] = useState<Event | null>(null);
  const [deleting, setDeleting] = useState(false);

  async function loadEvents() {
    setLoading(true);
    try {
      const data = await eventService.listEvents(false);
      setEvents(data);
      setError(null);
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadEvents();
  }, []);

  const stats = useMemo(() => {
    const upcoming = events.filter((event) => event.status !== 'PAST').length;
    const bookedSeats = events.reduce(
      (total, event) => total + (event.totalSeats - event.availableSeats),
      0,
    );
    return { upcoming, bookedSeats };
  }, [events]);

  async function handleDelete() {
    if (!pendingDelete) return;
    setDeleting(true);
    try {
      await eventService.deleteEvent(pendingDelete.id);
      pushToast('success', `Event ${pendingDelete.eventCode} deleted.`);
      setPendingDelete(null);
      await loadEvents();
    } catch (err) {
      pushToast('error', getApiErrorMessage(err));
      setPendingDelete(null);
    } finally {
      setDeleting(false);
    }
  }

  return (
    <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
      <header className="flex flex-wrap items-end justify-between gap-6">
        <div>
          <p className="flex items-center gap-2 font-text text-xs uppercase tracking-[0.8px] text-gold">
            <Users className="h-4 w-4" aria-hidden="true" /> Administration
          </p>
          <h1 className="mt-3 font-display text-4xl font-medium tracking-[-0.4px] text-ink">
            Event management
          </h1>
          <p className="mt-2 max-w-2xl font-text text-base text-bodytext">
            Create events, adjust seat inventory and inspect bookings.
          </p>
        </div>
        <Link to="/admin/events/new" className="btn-primary">
          <PlusCircle className="h-4 w-4" aria-hidden="true" /> Create event
        </Link>
      </header>

      <section className="mt-8 grid grid-cols-1 gap-4 md:grid-cols-3">
        <StatCard icon={CalendarDays} label="Total events" value={events.length} />
        <StatCard icon={CalendarPlus} label="Upcoming events" value={stats.upcoming} />
        <StatCard icon={Ticket} label="Tickets booked" value={stats.bookedSeats} />
      </section>

      <section className="mt-10">
        {loading && <Spinner label="Loading events…" />}
        {!loading && error && (
          <div role="alert" className="card border-l-4 border-error px-6 py-4 font-text text-sm text-[#AE2E24]">
            {error}
          </div>
        )}
        {!loading && !error && events.length === 0 && (
          <EmptyState
            title="No events yet"
            description="Create your first event to start selling tickets."
            action={
              <Link to="/admin/events/new" className="btn-primary btn-sm">
                <PlusCircle className="h-4 w-4" aria-hidden="true" /> Create event
              </Link>
            }
          />
        )}
        {!loading && !error && events.length > 0 && (
          <div className="card overflow-x-auto">
            <table className="w-full min-w-[900px] text-left font-text text-sm">
              <thead>
                <tr className="border-b border-hairline bg-[#F7F9FC] text-xs uppercase tracking-[0.8px] text-muted">
                  <th className="px-6 py-4">Event</th>
                  <th className="px-6 py-4">Date &amp; time</th>
                  <th className="px-6 py-4">Venue</th>
                  <th className="px-6 py-4">Price</th>
                  <th className="px-6 py-4">Seats</th>
                  <th className="px-6 py-4">Status</th>
                  <th className="px-6 py-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {events.map((event) => (
                  <tr key={event.id} className="table-row">
                    <td className="px-6 py-4">
                      <p className="font-mono text-xs uppercase tracking-[1.28px] text-brand">{event.eventCode}</p>
                      <p className="mt-1 font-medium text-faint">{event.name}</p>
                    </td>
                    <td className="px-6 py-4 text-muted">
                      {formatDate(event.eventDate)}
                      <br />
                      {formatTime(event.eventTime)}
                    </td>
                    <td className="px-6 py-4 text-muted">{event.venue}</td>
                    <td className="px-6 py-4 text-faint">₹{event.ticketPrice.toFixed(2)}</td>
                    <td className="px-6 py-4 text-muted">
                      {event.availableSeats} / {event.totalSeats}
                    </td>
                    <td className="px-6 py-4">
                      <Badge label={event.status} tone={eventStatusTone(event.status)} />
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex justify-end gap-2">
                        <button
                          type="button"
                          title="Edit event"
                          onClick={() => navigate(`/admin/events/${event.id}/edit`)}
                          className="flex h-10 w-10 items-center justify-center rounded-full border border-hairline text-faint hover:opacity-70"
                        >
                          <Pencil className="h-4 w-4" aria-hidden="true" />
                        </button>
                        <button
                          type="button"
                          title="Manage seats and bookings"
                          onClick={() => navigate(`/admin/events/${event.id}/seats`)}
                          className="flex h-10 w-10 items-center justify-center rounded-full border border-hairline text-faint hover:opacity-70"
                        >
                          <UsersRound className="h-4 w-4" aria-hidden="true" />
                        </button>
                        <button
                          type="button"
                          title="Delete event"
                          onClick={() => setPendingDelete(event)}
                          className="flex h-10 w-10 items-center justify-center rounded-full border border-hairline text-error hover:opacity-70"
                        >
                          <Trash2 className="h-4 w-4" aria-hidden="true" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <ConfirmDialog
        open={pendingDelete !== null}
        title="Delete event?"
        message={
          pendingDelete
            ? `Event "${pendingDelete.name}" (${pendingDelete.eventCode}) will be permanently deleted. Events with existing bookings cannot be deleted.`
            : ''
        }
        confirmLabel="Delete event"
        destructive
        loading={deleting}
        onConfirm={() => void handleDelete()}
        onCancel={() => setPendingDelete(null)}
      />
    </div>
  );
}
