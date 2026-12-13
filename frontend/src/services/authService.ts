import api from './api';
import type { LoginRequest, LoginResponse, RegisterRequest, User } from '../types';

const authService = {
  async login(payload: LoginRequest): Promise<LoginResponse> {
    const { data } = await api.post<LoginResponse>('/auth/login', payload);
    return data;
  },

  async register(payload: RegisterRequest): Promise<User> {
    const { data } = await api.post<User>('/auth/register', payload);
    return data;
  },

  async getProfile(): Promise<User> {
    const { data } = await api.get<User>('/auth/me');
    return data;
  },
};

export default authService;
