import { Home } from 'lucide-react';
import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="mx-auto flex max-w-[1200px] flex-col items-center px-6 py-24 text-center lg:px-10">
      <p className="font-display text-7xl font-bold text-brand">404</p>
      <h1 className="mt-4 font-display text-3xl font-medium text-ink">Page not found</h1>
      <p className="mt-2 max-w-md font-text text-base text-bodytext">
        The page you are looking for does not exist or may have been moved.
      </p>
      <Link to="/" className="btn-primary mt-8">
        <Home className="h-4 w-4" aria-hidden="true" /> Back to dashboard
      </Link>
    </div>
  );
}
