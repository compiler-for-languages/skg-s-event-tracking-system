import axios, { AxiosError } from 'axios';
import { useAuthStore } from '../stores/authStore';
import type { ApiResponse } from '../types';

/**
 * Single axios instance used by every service module. The dev server proxies
 * /api to the Spring Boot backend (see vite.config.ts); in production the same
 * relative path works behind any reverse proxy.
 */
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      useAuthStore.getState().logout();
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  },
);

/** Extracts the backend's uniform error envelope (or a fallback message). */
export function getApiErrorMessage(error: unknown): string {
  const axiosError = error as AxiosError<ApiResponse>;
  if (axiosError.response?.data?.message) {
    const details = axiosError.response.data.errors;
    const firstFieldError = details ? Object.values(details)[0] : undefined;
    return firstFieldError
      ? `${axiosError.response.data.message}: ${firstFieldError}`
      : axiosError.response.data.message;
  }
  if (axiosError.message === 'Network Error') {
    return 'Unable to reach the server. Please check that the backend is running.';
  }
  return 'Something went wrong. Please try again.';
}

/** Returns field-level validation errors reported by the backend. */
export function getApiFieldErrors(error: unknown): Record<string, string> {
  const axiosError = error as AxiosError<ApiResponse>;
  return axiosError.response?.data?.errors ?? {};
}

export default api;
