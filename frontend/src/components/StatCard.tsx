import type { LucideIcon } from 'lucide-react';

interface StatCardProps {
  icon: LucideIcon;
  label: string;
  value: string | number;
}

/** Compact metric tile used on the admin dashboard. */
export default function StatCard({ icon: Icon, label, value }: StatCardProps) {
  return (
    <div className="card flex items-center gap-4 px-6 py-5">
      <span className="flex h-12 w-12 items-center justify-center rounded-full bg-[#E9F2FF]">
        <Icon className="h-6 w-6 text-brand" aria-hidden="true" />
      </span>
      <div>
        <p className="font-text text-xs uppercase tracking-[0.8px] text-muted">{label}</p>
        <p className="mt-1 font-display text-2xl font-bold text-faint">{value}</p>
      </div>
    </div>
  );
}
