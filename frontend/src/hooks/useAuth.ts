import { useAuthStore } from '../stores/authStore';

/**
 * Convenience hook exposing the pieces of auth state that pages need.
 */
export function useAuth() {
  const token = useAuthStore((state) => state.token);
  const user = useAuthStore((state) => state.user);
  const logout = useAuthStore((state) => state.logout);

  return {
    token,
    user,
    logout,
    isAuthenticated: token !== null && user !== null,
    isAdmin: user?.role === 'ADMIN',
  };
}
