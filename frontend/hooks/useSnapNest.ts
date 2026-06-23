import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { photoService } from '@/services/photoService'
import { albumService, adminService } from '@/services/albumService'
import toast from 'react-hot-toast'

export function usePhotos(page = 0) {
  return useQuery({
    queryKey: ['photos', page],
    queryFn: () => photoService.getPhotos(page),
  })
}

export function useFavorites(page = 0) {
  return useQuery({
    queryKey: ['favorites', page],
    queryFn: () => photoService.getFavorites(page),
  })
}

export function useAlbums(page = 0) {
  return useQuery({
    queryKey: ['albums', page],
    queryFn: () => albumService.getAlbums(page),
  })
}

export function useDeletePhoto() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: photoService.delete,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['photos'] })
      toast.success('Photo deleted')
    },
    onError: () => toast.error('Failed to delete photo'),
  })
}

export function useToggleFavorite() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: photoService.toggleFavorite,
    onSuccess: () => qc.invalidateQueries({ queryKey: ['photos'] }),
  })
}

export function useCreateAlbum() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: albumService.create,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['albums'] })
      toast.success('Album created')
    },
    onError: () => toast.error('Failed to create album'),
  })
}

export function useAdminStats() {
  return useQuery({
    queryKey: ['admin', 'stats'],
    queryFn: adminService.getStats,
  })
}

export function useAdminUsers(page = 0) {
  return useQuery({
    queryKey: ['admin', 'users', page],
    queryFn: () => adminService.getUsers(page),
  })
}
