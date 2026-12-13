import { RotateCcw, Search } from 'lucide-react';
import type { FormEvent } from 'react';
import { EVENT_CATEGORIES, type EventCategory, type EventSearchCriteria } from '../types';

interface SearchFiltersProps {
  criteria: EventSearchCriteria;
  onChange: (criteria: EventSearchCriteria) => void;
  onSearch: () => void;
  onReset: () => void;
  searching: boolean;
}

/** Multi-criteria event search form backed by GET /api/events/search. */
export default function SearchFilters({ criteria, onChange, onSearch, onReset, searching }: SearchFiltersProps) {
  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onSearch();
  }

  const update = (patch: Partial<EventSearchCriteria>) => onChange({ ...criteria, ...patch });

  return (
    <form onSubmit={handleSubmit} className="card p-6">
      <div className="grid grid-cols-1 gap-5 md:grid-cols-2 xl:grid-cols-3">
        <div>
          <label htmlFor="search-name" className="field-label">Event name</label>
          <input
            id="search-name"
            type="text"
            className="input"
            placeholder="e.g. Tech Conference"
            value={criteria.name ?? ''}
            onChange={(event) => update({ name: event.target.value })}
          />
        </div>
        <div>
          <label htmlFor="search-venue" className="field-label">Venue</label>
          <input
            id="search-venue"
            type="text"
            className="input"
            placeholder="e.g. Bengaluru"
            value={criteria.venue ?? ''}
            onChange={(event) => update({ venue: event.target.value })}
          />
        </div>
        <div>
          <label htmlFor="search-category" className="field-label">Category</label>
          <select
            id="search-category"
            className="select"
            value={criteria.category ?? ''}
            onChange={(event) => update({ category: event.target.value as EventCategory | '' })}
          >
            <option value="">All categories</option>
            {EVENT_CATEGORIES.map((value) => (
              <option key={value} value={value}>
                {value.charAt(0) + value.slice(1).toLowerCase()}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label htmlFor="search-date-from" className="field-label">Date from</label>
          <input
            id="search-date-from"
            type="datetime-local"
            className="input"
            value={criteria.dateFrom ?? ''}
            onChange={(event) => update({ dateFrom: event.target.value })}
          />
        </div>
        <div>
          <label htmlFor="search-date-to" className="field-label">Date to</label>
          <input
            id="search-date-to"
            type="datetime-local"
            className="input"
            value={criteria.dateTo ?? ''}
            onChange={(event) => update({ dateTo: event.target.value })}
          />
        </div>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label htmlFor="search-min-price" className="field-label">Min price (₹)</label>
            <input
              id="search-min-price"
              type="number"
              min={0}
              step="0.01"
              className="input"
              placeholder="0"
              value={criteria.minPrice ?? ''}
              onChange={(event) => update({ minPrice: event.target.value === '' ? '' : Number(event.target.value) })}
            />
          </div>
          <div>
            <label htmlFor="search-max-price" className="field-label">Max price (₹)</label>
            <input
              id="search-max-price"
              type="number"
              min={0}
              step="0.01"
              className="input"
              placeholder="10000"
              value={criteria.maxPrice ?? ''}
              onChange={(event) => update({ maxPrice: event.target.value === '' ? '' : Number(event.target.value) })}
            />
          </div>
        </div>
      </div>

      <div className="mt-6 flex flex-wrap gap-3">
        <button type="submit" disabled={searching} className="btn-primary">
          <Search className="h-4 w-4" aria-hidden="true" />
          {searching ? 'Searching…' : 'Search'}
        </button>
        <button type="button" onClick={onReset} className="btn-light">
          <RotateCcw className="h-4 w-4" aria-hidden="true" /> Reset filters
        </button>
      </div>
    </form>
  );
}
