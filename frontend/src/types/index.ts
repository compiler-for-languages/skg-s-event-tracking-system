/** Shared API contracts for the SKG Event Organisers frontend. */

export type UserRole = 'CUSTOMER' | 'ADMIN';
export type BookingStatus = 'CONFIRMED' | 'CANCELLED';
export type EventStatus = 'UPCOMING' | 'SOLD_OUT' | 'PAST';

export type EventCategory =
  | 'CONFERENCE'
  | 'CONCERT'
  | 'WORKSHOP'
  | 'SPORTS'
  | 'THEATRE'
  | 'EXHIBITION'
  | 'SEMINAR'
  | 'CULTURAL'
  | 'LITERARY'
  | 'FOOD'
  | 'RELIGIOUS'
  | 'OTHER';

export const EVENT_CATEGORIES: EventCategory[] = [
  'CONFERENCE',
  'CONCERT',
  'WORKSHOP',
  'SPORTS',
  'THEATRE',
  'EXHIBITION',
  'SEMINAR',
  'CULTURAL',
  'LITERARY',
  'FOOD',
  'RELIGIOUS',
  'OTHER',
];

export interface User {
  id: number;
  fullName: string;
  email: string;
  role: UserRole;
  createdAt: string;
}

export interface Event {
  id: number;
  eventCode: string;
  name: string;
  description: string | null;
  venue: string;
  category: EventCategory;
  eventDate: string;
  eventTime: string;
  ticketPrice: number;
  totalSeats: number;
  availableSeats: number;
  status: EventStatus | string;
  createdAt: string;
  updatedAt: string;
}

export interface Booking {
  id: number;
  bookingReference: string;
  eventId: number;
  eventName: string;
  eventDate: string;
  eventTime: string;
  venue: string;
  tickets: number;
  totalPrice: number;
  status: BookingStatus;
  bookingDate: string;
}

export interface ApiResponse {
  timestamp: string;
  status: number;
  message: string;
  errors?: Record<string, string>;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresAt: string;
  user: User;
}

export interface EventRequest {
  eventCode: string;
  name: string;
  description?: string;
  venue: string;
  category: EventCategory;
  eventDate: string;
  ticketPrice: number;
  totalSeats: number;
}

export interface BookingRequest {
  tickets: number;
}

export interface EventSearchCriteria {
  name?: string;
  venue?: string;
  category?: EventCategory | '';
  dateFrom?: string;
  dateTo?: string;
  minPrice?: number | '';
  maxPrice?: number | '';
}
