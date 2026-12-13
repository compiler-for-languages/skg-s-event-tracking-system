import api from './api';
import type { Booking, Event, EventCategory, EventRequest, EventSearchCriteria } from '../types';

function toParams(criteria: EventSearchCriteria): Record<string, string> {
  const params: Record<string, string> = {};
  if (criteria.name?.trim()) params.name = criteria.name.trim();
  if (criteria.venue?.trim()) params.venue = criteria.venue.trim();
  if (criteria.category) params.category = criteria.category;
  if (criteria.dateFrom) params.dateFrom = `${criteria.dateFrom}:00`;
  if (criteria.dateTo) params.dateTo = `${criteria.dateTo}:00`;
  if (criteria.minPrice !== '' && criteria.minPrice !== undefined) params.minPrice = String(criteria.minPrice);
  if (criteria.maxPrice !== '' && criteria.maxPrice !== undefined) params.maxPrice = String(criteria.maxPrice);
  return params;
}

const eventService = {
  async listEvents(upcomingOnly = false): Promise<Event[]> {
    const { data } = await api.get<Event[]>('/events', { params: { upcoming: upcomingOnly } });
    return data;
  },

  async searchEvents(criteria: EventSearchCriteria): Promise<Event[]> {
    const { data } = await api.get<Event[]>('/events/search', { params: toParams(criteria) });
    return data;
  },

  async getEvent(id: number): Promise<Event> {
    const { data } = await api.get<Event>(`/events/${id}`);
    return data;
  },

  async createEvent(payload: EventRequest): Promise<Event> {
    const { data } = await api.post<Event>('/events', payload);
    return data;
  },

  async updateEvent(id: number, payload: EventRequest): Promise<Event> {
    const { data } = await api.put<Event>(`/events/${id}`, payload);
    return data;
  },

  async deleteEvent(id: number): Promise<void> {
    await api.delete(`/events/${id}`);
  },

  async addSeats(id: number, seats: number): Promise<Event> {
    const { data } = await api.post<Event>(`/events/${id}/add-seats`, { seats });
    return data;
  },

  async getEventBookings(id: number): Promise<Booking[]> {
    const { data } = await api.get<Booking[]>(`/events/${id}/bookings`);
    return data;
  },
};

export type { EventCategory };
export default eventService;
