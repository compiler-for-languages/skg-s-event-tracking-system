import Brand from './Brand';

export default function Footer() {
  return (
    <footer className="border-t border-hairline bg-white">
      <div className="mx-auto flex max-w-[1200px] flex-col items-start justify-between gap-6 px-6 py-8 md:flex-row md:items-center lg:px-10">
        <div>
          <Brand />
          <p className="mt-3 max-w-sm font-text text-sm text-muted">
            Enterprise event ticket booking and management — discover events,
            book seats and manage event inventory with confidence.
          </p>
        </div>
        <div className="font-text text-sm text-muted">
          <p>
            Created by{' '}
            <span className="font-medium text-faint">Shrikanth S Sanagoudar</span>
          </p>
          <p className="mt-1">© 2026 SKG Event Organisers. All rights reserved.</p>
        </div>
      </div>
    </footer>
  );
}
