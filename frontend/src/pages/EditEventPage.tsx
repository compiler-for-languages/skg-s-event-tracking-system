import { ArrowLeft } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import EventForm from '../components/EventForm';
import Spinner from '../components/Spinner';
import { getApiErrorMessage, getApiFieldErrors } from '../services/api';
import eventService from '../services/eventService';
import { useToastStore } from '../stores/toastStore';
import type { EventRequest } from '../types';

export default function EditEventPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const pushToast = useToastStore((state) => state.push);

  const [initial, setInitial] = useState<EventRequest | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  useEffect(() => {
    if (!id) return;
    let active = true;
    eventService
      .getEvent(Number(id))
      .then((event) => {
        if (active) {
          setInitial({
            eventCode: event.eventCode,
            name: event.name,
            description: event.description ?? '',
            venue: event.venue,
            category: event.category,
            eventDate: event.eventDate,
            ticketPrice: event.ticketPrice,
            totalSeats: event.totalSeats,
          });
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

  async function handleSubmit(payload: EventRequest) {
    if (!id) return;
    setSubmitting(true);
    setError(null);
    setFieldErrors({});
    try {
      const updated = await eventService.updateEvent(Number(id), payload);
      pushToast('success', `Event ${updated.eventCode} updated.`);
      navigate('/admin');
    } catch (err) {
      setError(getApiErrorMessage(err));
      setFieldErrors(getApiFieldErrors(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto max-w-[1200px] px-6 py-12 lg:px-10">
      <Link to="/admin" className="inline-flex items-center gap-2 font-text text-sm text-bodytext hover:text-ink">
        <ArrowLeft className="h-4 w-4" aria-hidden="true" /> Back to admin dashboard
      </Link>
      <h1 className="mt-6 font-display text-4xl font-medium tracking-[-0.4px] text-ink">Edit event</h1>

      {loading && <Spinner label="Loading event…" />}
      {!loading && error && !initial && (
        <div role="alert" className="mt-6 rounded-card border-l-4 border-error bg-[#FFEBE6] px-4 py-3 font-text text-sm text-[#AE2E24]">
          {error}
        </div>
      )}
      {!loading && initial && (
        <>
          {error && (
            <div role="alert" className="mt-6 rounded-card border-l-4 border-error bg-[#FFEBE6] px-4 py-3 font-text text-sm text-[#AE2E24]">
              {error}
            </div>
          )}
          <div className="mt-8">
            <EventForm
              initial={initial}
              submitLabel="Save changes"
              submitting={submitting}
              fieldErrors={fieldErrors}
              onSubmit={(payload) => void handleSubmit(payload)}
              onCancel={() => navigate('/admin')}
            />
          </div>
        </>
      )}
    </div>
  );
}
