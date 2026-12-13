import { Search } from 'lucide-react';
import { useCallback, useEffect, useRef, useState } from 'react';
import EmptyState from '../components/EmptyState';
import EventCard from '../components/EventCard';
import SearchFilters from '../components/SearchFilters';
import Spinner from '../components/Spinner';
import { getApiErrorMessage } from '../services/api';
import eventService from '../services/eventService';
import type { Event, EventSearchCriteria } from '../types';

const emptyCriteria: EventSearchCriteria = {
  name: '',
  venue: '',
  category: '',
  dateFrom: '',
  dateTo: '',
  minPrice: '',
  maxPrice: '',
};

export default function SearchPage() {
  const [criteria, setCriteria] = useState<EventSearchCriteria>(emptyCriteria);
  const [results, setResults] = useState<Event[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const hasSearched = useRef(false);

  const runSearch = useCallback(async (activeCriteria: EventSearchCriteria) => {
    setLoading(true);
    hasSearched.current = true;
    try {
      const data = await eventService.searchEvents(activeCriteria);
      setResults(data);
      setError(null);
    } catch (err) {
      setError(getApiErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  // Initial load: list everything so the page is never empty on arrival.
  useEffect(() => {
    void runSearch(emptyCriteria);
  }, [runSearch]);

  function handleReset() {
    setCriteria(emptyCriteria);
    void runSearch(emptyCriteria);
  }

  return (
    <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
      <header>
        <p className="flex items-center gap-2 font-text text-xs uppercase tracking-[0.8px] text-gold">
          <Search className="h-4 w-4" aria-hidden="true" /> Event search
        </p>
        <h1 className="mt-3 font-display text-4xl font-medium tracking-[-0.4px] text-ink">
          Find your next event
        </h1>
        <p className="mt-2 max-w-2xl font-text text-base text-bodytext">
          Search by name, venue, category, date range or price range. All
          availability data comes straight from the ticketing backend.
        </p>
      </header>

      <div className="mt-8">
        <SearchFilters
          criteria={criteria}
          onChange={setCriteria}
          onSearch={() => void runSearch(criteria)}
          onReset={handleReset}
          searching={loading}
        />
      </div>

      <section className="mt-10">
        {loading && <Spinner label="Searching events…" />}
        {!loading && error && (
          <div role="alert" className="card border-l-4 border-error px-6 py-4 font-text text-sm text-[#AE2E24]">
            {error}
          </div>
        )}
        {!loading && !error && results.length === 0 && (
          <EmptyState
            title="No matching events"
            description={
              hasSearched.current
                ? 'No events match your search criteria. Try broadening the filters.'
                : 'Start by applying one or more filters above.'
            }
          />
        )}
        {!loading && !error && results.length > 0 && (
          <>
            <p className="font-text text-sm text-bodytext">
              {results.length} event{results.length === 1 ? '' : 's'} found
            </p>
            <div className="mt-4 grid grid-cols-1 gap-6 md:grid-cols-2 xl:grid-cols-3">
              {results.map((event) => (
                <EventCard key={event.id} event={event} />
              ))}
            </div>
          </>
        )}
      </section>
    </div>
  );
}
