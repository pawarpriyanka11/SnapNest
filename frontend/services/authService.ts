import api from './api'
import { TokenResponse } from '@/types'

export const authService = {
  register: (data: { firstName: string; lastName: string; email: string; password: string }) =>
    api.post<TokenResponse>('/auth/register', data).then(r => r.data),

  login: (data: { email: string; password: string }) =>
    api.post<TokenResponse>('/auth/login', data).then(r => r.data),

  logout: () => api.post('/auth/logout'),

  forgotPassword: (email: string) =>
    api.post('/auth/forgot-password', { email }),

  resetPassword: (token: string, newPassword: string) =>
    api.post('/auth/reset-password', { token, newPassword }),
}
