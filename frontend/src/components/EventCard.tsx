import { Clock, MapPin, Ticket } from 'lucide-react';
import { Link } from 'react-router-dom';
import type { Event } from '../types';
import { formatDate, formatTime } from '../utils/format';
import Badge, { eventStatusTone } from './Badge';

interface EventCardProps {
  event: Event;
}

export default function EventCard({ event }: EventCardProps) {
  return (
    <article className="card card-hover flex flex-col overflow-hidden">
      {/* Decorative category band — colour blocking, not semantic colour */}
      <div className="flex items-center justify-between bg-surface px-6 py-3">
        <span className="chip bg-white/20 text-ink">{event.category}</span>
        <Badge label={event.status} tone={eventStatusTone(event.status)} />
      </div>

      <div className="flex flex-1 flex-col p-6">
        <p className="font-mono text-xs uppercase tracking-[1.28px] text-brand">{event.eventCode}</p>
        <h3 className="mt-2 font-display text-xl font-bold leading-snug text-faint">
          {event.name}
        </h3>
        {event.description && (
          <p className="mt-2 line-clamp-2 font-text text-sm text-muted">{event.description}</p>
        )}

        <dl className="mt-4 space-y-2 font-text text-sm text-muted">
          <div className="flex items-center gap-2">
            <Clock className="h-4 w-4 text-bodytext" aria-hidden="true" />
            <dd>
              {formatDate(event.eventDate)} · {formatTime(event.eventTime)}
            </dd>
          </div>
          <div className="flex items-center gap-2">
            <MapPin className="h-4 w-4 text-bodytext" aria-hidden="true" />
            <dd>{event.venue}</dd>
          </div>
          <div className="flex items-center gap-2">
            <Ticket className="h-4 w-4 text-bodytext" aria-hidden="true" />
            <dd>
              {event.availableSeats} of {event.totalSeats} seats available
            </dd>
          </div>
        </dl>

        <div className="mt-6 flex items-center justify-between border-t border-hairline pt-4">
          <p className="font-display text-lg font-bold text-faint">₹{event.ticketPrice.toFixed(2)}</p>
          <Link to={`/events/${event.id}`} className="btn-light btn-sm">
            View details
          </Link>
        </div>
      </div>
    </article>
  );
}
