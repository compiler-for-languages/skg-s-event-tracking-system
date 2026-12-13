import { create } from 'zustand';

export type ToastType = 'success' | 'error' | 'info';

export interface Toast {
  id: number;
  type: ToastType;
  message: string;
}

interface ToastState {
  toasts: Toast[];
  push: (type: ToastType, message: string) => void;
  remove: (id: number) => void;
}

let nextId = 1;

/** Lightweight toast queue shared by pages and components. */
export const useToastStore = create<ToastState>((set) => ({
  toasts: [],
  push: (type, message) =>
    set((state) => ({
      toasts: [...state.toasts, { id: nextId++, type, message }].slice(-4),
    })),
  remove: (id) =>
    set((state) => ({ toasts: state.toasts.filter((toast) => toast.id !== id) })),
}));
