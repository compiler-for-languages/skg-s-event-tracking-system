import { Ticket } from 'lucide-react';
import { Link } from 'react-router-dom';

interface BrandProps {
  /** Renders the wordmark in white for dark backgrounds. */
  onDark?: boolean;
  to?: string;
}

export default function Brand({ onDark = false, to = '/' }: BrandProps) {
  return (
    <Link to={to} className="flex items-center gap-3">
      <span className="flex h-10 w-10 items-center justify-center rounded-[12px] bg-brand">
        <Ticket className="h-5 w-5 text-white" aria-hidden="true" />
      </span>
      <span
        className={`font-display text-sm font-bold uppercase leading-tight tracking-[0.16em] ${
          onDark ? 'text-ink' : 'text-faint'
        }`}
      >
        SKG Event
        <br />
        Organisers
      </span>
    </Link>
  );
}
