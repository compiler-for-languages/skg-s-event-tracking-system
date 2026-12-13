import { titleCase } from '../utils/format';

type BadgeTone = 'neutral' | 'success' | 'warning' | 'error' | 'brand';

const tones: Record<BadgeTone, string> = {
  neutral: 'bg-[#F1F2F4] text-muted',
  success: 'bg-[#E3FCEF] text-[#216E4E]',
  warning: 'bg-[#FFFAE6] text-[#7F5F01]',
  error: 'bg-[#FFEBE6] text-[#AE2E24]',
  brand: 'bg-[#E9F2FF] text-[#0C4A9E]',
};

interface BadgeProps {
  label: string;
  tone?: BadgeTone;
}

/** Small status pill used across cards and tables. */
export default function Badge({ label, tone = 'neutral' }: BadgeProps) {
  return <span className={`chip ${tones[tone]}`}>{titleCase(label)}</span>;
}

/** Maps an event status string to the matching badge tone. */
export function eventStatusTone(status: string): BadgeTone {
  if (status === 'UPCOMING') return 'success';
  if (status === 'SOLD_OUT') return 'warning';
  if (status === 'PAST') return 'neutral';
  return 'neutral';
}

/** Maps a booking status string to the matching badge tone. */
export function bookingStatusTone(status: string): BadgeTone {
  return status === 'CONFIRMED' ? 'success' : 'error';
}
