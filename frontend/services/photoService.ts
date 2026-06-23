import api from './api'
import { PageResponse, Photo } from '@/types'

export const photoService = {
  upload: (file: File, albumId?: number) => {
    const form = new FormData()
    form.append('file', file)
    if (albumId) form.append('albumId', String(albumId))
    return api.post<Photo>('/photos/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then(r => r.data)
  },

  getPhotos: (page = 0, size = 20) =>
    api.get<PageResponse<Photo>>(`/photos?page=${page}&size=${size}`).then(r => r.data),

  getPhoto: (id: number) =>
    api.get<Photo>(`/photos/${id}`).then(r => r.data),

  delete: (id: number) => api.delete(`/photos/${id}`),

  toggleFavorite: (id: number) =>
    api.patch<Photo>(`/photos/${id}/favorite`).then(r => r.data),

  move: (id: number, albumId: number | null) =>
    api.patch<Photo>(`/photos/${id}/move`, { albumId }).then(r => r.data),

  search: (params: { filename?: string; date?: string; albumId?: number; page?: number; size?: number }) =>
    api.get<PageResponse<Photo>>('/photos/search', { params }).then(r => r.data),

  getFavorites: (page = 0, size = 20) =>
    api.get<PageResponse<Photo>>(`/photos/favorites?page=${page}&size=${size}`).then(r => r.data),
}
