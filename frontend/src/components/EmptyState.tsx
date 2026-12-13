import { CalendarX } from 'lucide-react';
import type { ReactNode } from 'react';

interface EmptyStateProps {
  title: string;
  description: string;
  action?: ReactNode;
}

/** Friendly placeholder for empty lists and search results. */
export default function EmptyState({ title, description, action }: EmptyStateProps) {
  return (
    <div className="card flex flex-col items-center gap-4 px-8 py-16 text-center">
      <span className="flex h-16 w-16 items-center justify-center rounded-full bg-[#F1F2F4]">
        <CalendarX className="h-8 w-8 text-muted" aria-hidden="true" />
      </span>
      <h3 className="font-display text-xl font-medium text-faint">{title}</h3>
      <p className="max-w-md font-text text-sm text-muted">{description}</p>
      {action}
    </div>
  );
}
