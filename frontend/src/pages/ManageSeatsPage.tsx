import { ArrowLeft, Armchair, PlusCircle } from 'lucide-react';
import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import Badge, { bookingStatusTone, eventStatusTone } from '../components/Badge';
import Spinner from '../components/Spinner';
import { getApiErrorMessage } from '../services/api';
import eventService from '../services/eventService';
import { useToastStore } from '../stores/toastStore';
import type { Booking, Event } from '../types';
import { formatDate, formatTime } from '../utils/format';

export default function ManageSeatsPage() {
  const { id } = useParams<{ id: string }>();
  const pushToast = useToastStore((state) => state.push);

  const [event, setEvent] = useState<Event | null>(null);
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [seats, setSeats] = useState(10);
  const [adding, setAdding] = useState(false);

  const loadAll = useCallback(async () => {
    if (!id) return;
    setLoading(true);
    try {
      const [eventData, bookingData] = await Promise.all([
        eventService.getEvent(Number(id)),
        eventService.getEventBookings(Number(id)),
      ]);
      setEvent(eventData);
      setBookings(bookingData);
      setError(null);
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    void loadAll();
  }, [loadAll]);

  async function handleAddSeats(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!id || seats < 1) return;
    setAdding(true);
    try {
      const updated = await eventService.addSeats(Number(id), seats);
      setEvent(updated);
      pushToast('success', `${seats} seat(s) added. Available: ${updated.availableSeats}.`);
      setSeats(10);
    } catch (err) {
      pushToast('error', getApiErrorMessage(err));
    } finally {
      setAdding(false);
    }
  }

  return (
    <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
      <Link to="/admin" className="inline-flex items-center gap-2 font-text text-sm text-bodytext hover:text-ink">
        <ArrowLeft className="h-4 w-4" aria-hidden="true" /> Back to admin dashboard
      </Link>
      <h1 className="mt-6 font-display text-4xl font-medium tracking-[-0.4px] text-ink">
        Manage seats &amp; bookings
      </h1>

      {loading && <Spinner label="Loading event inventory…" />}
      {!loading && error && (
        <div role="alert" className="mt-6 rounded-card border-l-4 border-error bg-[#FFEBE6] px-4 py-3 font-text text-sm text-[#AE2E24]">
          {error}
        </div>
      )}

      {!loading && event && (
        <>
          <section className="mt-8 grid grid-cols-1 gap-8 lg:grid-cols-3">
            <div className="card p-8 lg:col-span-2">
              <div className="flex flex-wrap items-center gap-3">
                <span className="font-mono text-xs uppercase tracking-[1.28px] text-brand">{event.eventCode}</span>
                <Badge label={event.status} tone={eventStatusTone(event.status)} />
              </div>
              <h2 className="mt-2 font-display text-2xl font-bold text-faint">{event.name}</h2>
              <p className="mt-1 font-text text-sm text-muted">
                {formatDate(event.eventDate)} · {formatTime(event.eventTime)} · {event.venue}
              </p>

              <dl className="mt-6 grid grid-cols-3 gap-4 border-t border-hairline pt-6 text-center">
                <div>
                  <dt className="font-text text-xs uppercase tracking-[0.8px] text-muted">Total seats</dt>
                  <dd className="mt-1 font-display text-3xl font-bold text-faint">{event.totalSeats}</dd>
                </div>
                <div>
                  <dt className="font-text text-xs uppercase tracking-[0.8px] text-muted">Available</dt>
                  <dd className="mt-1 font-display text-3xl font-bold text-success">{event.availableSeats}</dd>
                </div>
                <div>
                  <dt className="font-text text-xs uppercase tracking-[0.8px] text-muted">Booked</dt>
                  <dd className="mt-1 font-display text-3xl font-bold text-brand">
                    {event.totalSeats - event.availableSeats}
                  </dd>
                </div>
              </dl>
            </div>

            <div className="card p-8">
              <span className="flex h-12 w-12 items-center justify-center rounded-full bg-[#E9F2FF]">
                <Armchair className="h-6 w-6 text-brand" aria-hidden="true" />
              </span>
              <h2 className="mt-4 font-display text-xl font-bold text-faint">Add seats</h2>
              <p className="mt-1 font-text text-sm text-muted">
                Increase the capacity of this event. New seats become available
                for booking immediately.
              </p>
              <form onSubmit={(event) => void handleAddSeats(event)} className="mt-6">
                <label htmlFor="add-seats" className="field-label">Seats to add</label>
                <input
                  id="add-seats"
                  type="number"
                  min={1}
                  className="input"
                  value={seats}
                  onChange={(event) => setSeats(Number(event.target.value))}
                />
                <button type="submit" disabled={adding || seats < 1} className="btn-primary mt-4 w-full">
                  <PlusCircle className="h-4 w-4" aria-hidden="true" />
                  {adding ? 'Adding…' : 'Add seats'}
                </button>
              </form>
            </div>
          </section>

          <section className="mt-10">
            <h2 className="font-display text-2xl font-bold text-ink">Event bookings</h2>
            {bookings.length === 0 ? (
              <div className="card mt-4 px-6 py-10 text-center font-text text-sm text-muted">
                No bookings have been made for this event yet.
              </div>
            ) : (
              <div className="card mt-4 overflow-x-auto">
                <table className="w-full min-w-[720px] text-left font-text text-sm">
                  <thead>
                    <tr className="border-b border-hairline bg-[#F7F9FC] text-xs uppercase tracking-[0.8px] text-muted">
                      <th className="px-6 py-4">Reference</th>
                      <th className="px-6 py-4">Booked on</th>
                      <th className="px-6 py-4">Tickets</th>
                      <th className="px-6 py-4">Total</th>
                      <th className="px-6 py-4">Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {bookings.map((booking) => (
                      <tr key={booking.id} className="table-row">
                        <td className="px-6 py-4 font-mono text-xs uppercase tracking-[1.28px] text-brand">
                          {booking.bookingReference}
                        </td>
                        <td className="px-6 py-4 text-muted">{formatDate(booking.bookingDate)}</td>
                        <td className="px-6 py-4 text-faint">{booking.tickets}</td>
                        <td className="px-6 py-4 text-faint">₹{booking.totalPrice.toFixed(2)}</td>
                        <td className="px-6 py-4">
                          <Badge label={booking.status} tone={bookingStatusTone(booking.status)} />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}
