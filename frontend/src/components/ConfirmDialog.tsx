import { AlertTriangle } from 'lucide-react';

interface ConfirmDialogProps {
  open: boolean;
  title: string;
  message: string;
  confirmLabel?: string;
  destructive?: boolean;
  loading?: boolean;
  onConfirm: () => void;
  onCancel: () => void;
}

/** Modal confirmation dialog used before destructive or money-affecting actions. */
export default function ConfirmDialog({
  open,
  title,
  message,
  confirmLabel = 'Confirm',
  destructive = false,
  loading = false,
  onConfirm,
  onCancel,
}: ConfirmDialogProps) {
  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-[9999] flex items-center justify-center bg-black/50 px-6"
      role="dialog"
      aria-modal="true"
      aria-labelledby="confirm-dialog-title"
    >
      <div className="w-full max-w-md rounded-card bg-white p-8 shadow-overlay">
        <span className="flex h-12 w-12 items-center justify-center rounded-full bg-[#FFFAE6]">
          <AlertTriangle className="h-6 w-6 text-warning" aria-hidden="true" />
        </span>
        <h2 id="confirm-dialog-title" className="mt-4 font-display text-2xl font-medium text-faint">
          {title}
        </h2>
        <p className="mt-2 font-text text-sm text-muted">{message}</p>
        <div className="mt-8 flex justify-end gap-3">
          <button type="button" onClick={onCancel} disabled={loading} className="btn-light btn-sm">
            Cancel
          </button>
          <button
            type="button"
            onClick={onConfirm}
            disabled={loading}
            className={`btn-sm ${destructive ? 'btn-danger' : 'btn-primary'}`}
          >
            {loading ? 'Please wait…' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
}
