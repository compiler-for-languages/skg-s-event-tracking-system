import { ArrowLeft } from 'lucide-react';
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import EventForm from '../components/EventForm';
import { getApiErrorMessage, getApiFieldErrors } from '../services/api';
import eventService from '../services/eventService';
import { useToastStore } from '../stores/toastStore';
import type { EventRequest } from '../types';

export default function CreateEventPage() {
  const navigate = useNavigate();
  const pushToast = useToastStore((state) => state.push);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  async function handleSubmit(payload: EventRequest) {
    setSubmitting(true);
    setError(null);
    setFieldErrors({});
    try {
      const created = await eventService.createEvent(payload);
      pushToast('success', `Event ${created.eventCode} created.`);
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
      <h1 className="mt-6 font-display text-4xl font-medium tracking-[-0.4px] text-ink">Create event</h1>
      <p className="mt-2 max-w-2xl font-text text-base text-bodytext">
        Event codes must be unique. All seats are available for booking immediately.
      </p>

      {error && (
        <div role="alert" className="mt-6 rounded-card border-l-4 border-error bg-[#FFEBE6] px-4 py-3 font-text text-sm text-[#AE2E24]">
          {error}
        </div>
      )}

      <div className="mt-8">
        <EventForm
          submitLabel="Create event"
          submitting={submitting}
          fieldErrors={fieldErrors}
          onSubmit={(payload) => void handleSubmit(payload)}
          onCancel={() => navigate('/admin')}
        />
      </div>
    </div>
  );
}
