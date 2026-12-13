import { CheckCircle2, Info, X, XCircle } from 'lucide-react';
import { useEffect } from 'react';
import { useToastStore } from '../stores/toastStore';

const styles = {
  success: 'border-success bg-[#E3FCEF] text-[#216E4E]',
  error: 'border-error bg-[#FFEBE6] text-[#AE2E24]',
  info: 'border-brand bg-[#E9F2FF] text-[#0C4A9E]',
} as const;

const icons = {
  success: CheckCircle2,
  error: XCircle,
  info: Info,
} as const;

function ToastItem({ id, type, message }: { id: number; type: keyof typeof styles; message: string }) {
  const remove = useToastStore((state) => state.remove);
  const Icon = icons[type];

  useEffect(() => {
    const timer = setTimeout(() => remove(id), 5000);
    return () => clearTimeout(timer);
  }, [id, remove]);

  return (
    <div
      role="status"
      className={`flex w-80 items-start gap-3 rounded-card border-l-4 px-4 py-3 shadow-overlay ${styles[type]}`}
    >
      <Icon className="mt-0.5 h-5 w-5 shrink-0" aria-hidden="true" />
      <p className="flex-1 font-text text-sm">{message}</p>
      <button
        type="button"
        onClick={() => remove(id)}
        aria-label="Dismiss notification"
        className="opacity-60 transition-opacity hover:opacity-100"
      >
        <X className="h-4 w-4" />
      </button>
    </div>
  );
}

/** Fixed notification stack rendered above every page. */
export default function ToastContainer() {
  const toasts = useToastStore((state) => state.toasts);

  return (
    <div className="pointer-events-none fixed right-6 top-6 z-[9999] flex flex-col gap-3">
      {toasts.map((toast) => (
        <div key={toast.id} className="pointer-events-auto">
          <ToastItem {...toast} />
        </div>
      ))}
    </div>
  );
}
