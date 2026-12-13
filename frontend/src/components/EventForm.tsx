import type { FormEvent } from 'react';
import { useState } from 'react';
import { EVENT_CATEGORIES, type EventCategory, type EventRequest } from '../types';
import { toDateTimeLocal } from '../utils/format';

interface EventFormProps {
  initial?: EventRequest;
  submitLabel: string;
  submitting: boolean;
  fieldErrors: Record<string, string>;
  onSubmit: (payload: EventRequest) => void;
  onCancel: () => void;
}

const emptyForm: EventRequest = {
  eventCode: '',
  name: '',
  description: '',
  venue: '',
  category: 'CONFERENCE',
  eventDate: '',
  ticketPrice: 0,
  totalSeats: 1,
};

/** Shared create/edit form for admin event management. */
export default function EventForm({
  initial,
  submitLabel,
  submitting,
  fieldErrors,
  onSubmit,
  onCancel,
}: EventFormProps) {
  const [form, setForm] = useState<EventRequest>(() =>
    initial
      ? { ...initial, eventDate: initial.eventDate ? toDateTimeLocal(initial.eventDate) : '' }
      : emptyForm,
  );

  const update = (patch: Partial<EventRequest>) => setForm((current) => ({ ...current, ...patch }));

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onSubmit({ ...form, eventDate: form.eventDate ? `${form.eventDate}:00` : form.eventDate });
  }

  return (
    <form onSubmit={handleSubmit} className="card p-8" noValidate>
      <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
        <div>
          <label htmlFor="event-code" className="field-label">Event code</label>
          <input
            id="event-code"
            type="text"
            required
            className="input"
            placeholder="TECH-CONF-2026"
            value={form.eventCode}
            onChange={(event) => update({ eventCode: event.target.value })}
          />
          {fieldErrors.eventCode && <p className="mt-1 font-text text-xs text-error">{fieldErrors.eventCode}</p>}
        </div>
        <div>
          <label htmlFor="event-name" className="field-label">Event name</label>
          <input
            id="event-name"
            type="text"
            required
            className="input"
            placeholder="Tech Conference 2026"
            value={form.name}
            onChange={(event) => update({ name: event.target.value })}
          />
          {fieldErrors.name && <p className="mt-1 font-text text-xs text-error">{fieldErrors.name}</p>}
        </div>
        <div>
          <label htmlFor="event-venue" className="field-label">Venue</label>
          <input
            id="event-venue"
            type="text"
            required
            className="input"
            placeholder="Bengaluru Convention Centre"
            value={form.venue}
            onChange={(event) => update({ venue: event.target.value })}
          />
          {fieldErrors.venue && <p className="mt-1 font-text text-xs text-error">{fieldErrors.venue}</p>}
        </div>
        <div>
          <label htmlFor="event-category" className="field-label">Category</label>
          <select
            id="event-category"
            className="select"
            value={form.category}
            onChange={(event) => update({ category: event.target.value as EventCategory })}
          >
            {EVENT_CATEGORIES.map((value) => (
              <option key={value} value={value}>
                {value.charAt(0) + value.slice(1).toLowerCase()}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="event-date" className="field-label">Event date and time</label>
          <input
            id="event-date"
            type="datetime-local"
            required
            className="input"
            value={form.eventDate}
            onChange={(event) => update({ eventDate: event.target.value })}
          />
          {fieldErrors.eventDate && <p className="mt-1 font-text text-xs text-error">{fieldErrors.eventDate}</p>}
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label htmlFor="event-price" className="field-label">Ticket price (₹)</label>
            <input
              id="event-price"
              type="number"
              required
              min={0}
              step="0.01"
              className="input"
              value={form.ticketPrice}
              onChange={(event) => update({ ticketPrice: Number(event.target.value) })}
            />
            {fieldErrors.ticketPrice && (
              <p className="mt-1 font-text text-xs text-error">{fieldErrors.ticketPrice}</p>
            )}
          </div>
          <div>
            <label htmlFor="event-seats" className="field-label">Total seats</label>
            <input
              id="event-seats"
              type="number"
              required
              min={1}
              className="input"
              value={form.totalSeats}
              onChange={(event) => update({ totalSeats: Number(event.target.value) })}
            />
            {fieldErrors.totalSeats && (
              <p className="mt-1 font-text text-xs text-error">{fieldErrors.totalSeats}</p>
            )}
          </div>
        </div>
        <div className="md:col-span-2">
          <label htmlFor="event-description" className="field-label">Description</label>
          <textarea
            id="event-description"
            rows={4}
            className="input h-auto py-3"
            placeholder="What is this event about?"
            value={form.description ?? ''}
            onChange={(event) => update({ description: event.target.value })}
          />
          {fieldErrors.description && (
            <p className="mt-1 font-text text-xs text-error">{fieldErrors.description}</p>
          )}
        </div>
      </div>

      <div className="mt-8 flex flex-wrap gap-3">
        <button type="submit" disabled={submitting} className="btn-primary">
          {submitting ? 'Saving…' : submitLabel}
        </button>
        <button type="button" onClick={onCancel} disabled={submitting} className="btn-light">
          Cancel
        </button>
      </div>
    </form>
  );
}
