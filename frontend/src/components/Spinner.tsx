import { Loader2 } from 'lucide-react';

interface SpinnerProps {
  label?: string;
}

/** Centred loading indicator with an accessible label. */
export default function Spinner({ label = 'Loading…' }: SpinnerProps) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 py-16" role="status">
      <Loader2 className="h-8 w-8 animate-spin text-brand" aria-hidden="true" />
      <p className="font-text text-sm text-bodytext">{label}</p>
    </div>
  );
}
