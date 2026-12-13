import { Search, Sparkles } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import Badge, { eventStatusTone } from '../components/Badge';
import EmptyState from '../components/EmptyState';
import EventCard from '../components/EventCard';
import Spinner from '../components/Spinner';
import { getApiErrorMessage } from '../services/api';
import eventService from '../services/eventService';
import type { Event } from '../types';
import { EVENT_CATEGORIES } from '../types';

type QuickFilter = 'ALL' | 'UPCOMING' | 'PAST';

export default function DashboardPage() {
  const [events, setEvents] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [quickFilter, setQuickFilter] = useState<QuickFilter>('ALL');
  const [category, setCategory] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    eventService
      .listEvents(false)
      .then((data) => {
        if (active) {
          setEvents(data);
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
  }, []);

  const filtered = useMemo(
    () =>
      events.filter((event) => {
        const matchesQuick =
          quickFilter === 'ALL' ||
          (quickFilter === 'UPCOMING' && event.status !== 'PAST') ||
          (quickFilter === 'PAST' && event.status === 'PAST');
        const matchesCategory = !category || event.category === category;
        return matchesQuick && matchesCategory;
      }),
    [events, quickFilter, category],
  );

  const stats = useMemo(() => {
    const upcoming = events.filter((event) => event.status !== 'PAST').length;
    const soldOut = events.filter((event) => event.status === 'SOLD_OUT').length;
    const seats = events.reduce((total, event) => total + event.availableSeats, 0);
    return { upcoming, soldOut, seats };
  }, [events]);

  return (
    <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
      {/* Hero */}
      <section className="flex flex-col gap-8 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <p className="flex items-center gap-2 font-text text-xs uppercase tracking-[0.8px] text-gold">
            <Sparkles className="h-4 w-4" aria-hidden="true" /> SKG Event Organisers
          </p>
          <h1 className="mt-4 max-w-2xl font-display text-5xl font-medium leading-[1.08] tracking-[-0.96px] text-ink lg:text-6xl">
            Discover events worth your time.
          </h1>
          <p className="mt-4 max-w-xl font-text text-lg text-bodytext">
            From conferences to concerts — find your next event and book your
            seat in seconds.
          </p>
        </div>
        <Link to="/search" className="btn-primary self-start lg:self-auto">
          <Search className="h-4 w-4" aria-hidden="true" /> Search events
        </Link>
      </section>

      {/* Stats strip */}
      <section className="mt-12 grid grid-cols-2 gap-4 lg:grid-cols-4">
        {[
          { label: 'Total events', value: events.length },
          { label: 'Upcoming events', value: stats.upcoming },
          { label: 'Sold out', value: stats.soldOut },
          { label: 'Seats available', value: stats.seats },
        ].map((stat) => (
          <div key={stat.label} className="card px-6 py-5">
            <p className="font-text text-xs uppercase tracking-[0.8px] text-muted">{stat.label}</p>
            <p className="mt-2 font-display text-3xl font-bold text-faint">{stat.value}</p>
          </div>
        ))}
      </section>

      {/* Filters */}
      <section className="mt-12 flex flex-wrap items-center gap-3">
        {(['ALL', 'UPCOMING', 'PAST'] as QuickFilter[]).map((filter) => (
          <button
            key={filter}
            type="button"
            onClick={() => setQuickFilter(filter)}
            className={`btn btn-sm ${
              quickFilter === filter
                ? 'bg-brand text-white'
                : 'border-2 border-hairline bg-white text-faint hover:opacity-80'
            }`}
          >
            {filter === 'ALL' ? 'All events' : filter === 'UPCOMING' ? 'Upcoming' : 'Past'}
          </button>
        ))}
        <select
          aria-label="Filter by category"
          value={category}
          onChange={(event) => setCategory(event.target.value)}
          className="select max-w-[220px]"
        >
          <option value="">All categories</option>
          {EVENT_CATEGORIES.map((value) => (
            <option key={value} value={value}>
              {value.charAt(0) + value.slice(1).toLowerCase()}
            </option>
          ))}
        </select>
      </section>

      {/* Event grid */}
      <section className="mt-8">
        {loading && <Spinner label="Loading events…" />}
        {error && (
          <div role="alert" className="card border-l-4 border-error px-6 py-4 font-text text-sm text-[#AE2E24]">
            {error}
          </div>
        )}
        {!loading && !error && filtered.length === 0 && (
          <EmptyState
            title="No events found"
            description="There are no events matching your filters yet. Try adjusting the filters or check back soon."
            action={
              <Link to="/search" className="btn-primary btn-sm">
                <Search className="h-4 w-4" aria-hidden="true" /> Open advanced search
              </Link>
            }
          />
        )}
        {!loading && !error && filtered.length > 0 && (
          <div className="grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-3">
            {filtered.map((event) => (
              <EventCard key={event.id} event={event} />
            ))}
          </div>
        )}
      </section>

      {/* Event count summary */}
      {!loading && !error && filtered.length > 0 && (
        <p className="mt-8 font-text text-sm text-bodytext">
          Showing {filtered.length} of {events.length} events{' '}
          <Badge label={quickFilter} tone="brand" />
        </p>
      )}
    </div>
  );
}
