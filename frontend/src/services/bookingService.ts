import api from './api';
import type { Booking } from '../types';

const bookingService = {
  async bookTickets(eventId: number, tickets: number): Promise<Booking> {
    const { data } = await api.post<Booking>(`/events/${eventId}/book`, { tickets });
    return data;
  },

  async myBookings(): Promise<Booking[]> {
    const { data } = await api.get<Booking[]>('/bookings/me');
    return data;
  },

  async cancelBooking(bookingId: number): Promise<Booking> {
    const { data } = await api.post<Booking>(`/bookings/${bookingId}/cancel`);
    return data;
  },
};

export default bookingService;
