import api from './api'
import { Album, PageResponse, PlatformStats, SharedLink, User } from '@/types'

export const albumService = {
  create: (data: { name: string; description?: string }) =>
    api.post<Album>('/albums', data).then(r => r.data),

  getAlbums: (page = 0, size = 20) =>
    api.get<PageResponse<Album>>(`/albums?page=${page}&size=${size}`).then(r => r.data),

  getAlbum: (id: number) =>
    api.get<Album>(`/albums/${id}`).then(r => r.data),

  update: (id: number, data: { name: string; description?: string }) =>
    api.put<Album>(`/albums/${id}`, data).then(r => r.data),

  delete: (id: number) => api.delete(`/albums/${id}`),
}

export const shareService = {
  create: (photoId: number, expiryDate?: string) =>
    api.post<SharedLink>('/share', { photoId, expiryDate }).then(r => r.data),

  getMyLinks: () =>
    api.get<SharedLink[]>('/share').then(r => r.data),

  revoke: (id: number) => api.delete(`/share/${id}`),
}

export const adminService = {
  getStats: () =>
    api.get<PlatformStats>('/admin/stats').then(r => r.data),

  getUsers: (page = 0, size = 20) =>
    api.get<PageResponse<User>>(`/admin/users?page=${page}&size=${size}`).then(r => r.data),

  updateUser: (id: number, data: Partial<{ firstName: string; lastName: string; role: string; status: string; storageQuota: number }>) =>
    api.patch<User>(`/admin/users/${id}`, data).then(r => r.data),

  disableUser: (id: number) =>
    api.patch<User>(`/admin/users/${id}/disable`).then(r => r.data),

  deleteUser: (id: number) => api.delete(`/admin/users/${id}`),
}
