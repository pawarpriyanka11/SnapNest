'use client'
import Image from 'next/image'
import { Heart, Trash2, Share2, FolderInput } from 'lucide-react'
import { Photo } from '@/types'
import { useDeletePhoto, useToggleFavorite } from '@/hooks/useSnapNest'
import { cn } from '@/utils'

interface Props {
  photos: Photo[]
  loading?: boolean
  onShare?: (photo: Photo) => void
}

function Skeleton() {
  return (
    <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-2">
      {Array.from({ length: 15 }).map((_, i) => (
        <div key={i} className="skeleton aspect-square rounded-lg" />
      ))}
    </div>
  )
}

export default function PhotoGrid({ photos, loading, onShare }: Props) {
  const deletePhoto = useDeletePhoto()
  const toggleFav = useToggleFavorite()

  if (loading) return <Skeleton />
  if (!photos.length) return (
    <div className="flex flex-col items-center justify-center py-24 text-slate-400">
      <p className="text-lg">No photos yet</p>
      <p className="text-sm mt-1">Upload your first photo to get started</p>
    </div>
  )

  return (
    <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 gap-2">
      {photos.map(photo => (
        <div key={photo.id} className="group relative aspect-square rounded-lg overflow-hidden bg-slate-100 dark:bg-slate-800">
          <Image src={photo.fileUrl} alt={photo.originalName} fill className="object-cover" sizes="(max-width: 640px) 50vw, 20vw" />
          <div className="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-end p-2 gap-1">
            <button onClick={() => toggleFav.mutate(photo.id)}
              className={cn('p-1.5 rounded-full bg-white/20 hover:bg-white/40 transition',
                photo.isFavorite ? 'text-red-400' : 'text-white')}>
              <Heart size={14} fill={photo.isFavorite ? 'currentColor' : 'none'} />
            </button>
            {onShare && (
              <button onClick={() => onShare(photo)}
                className="p-1.5 rounded-full bg-white/20 hover:bg-white/40 transition text-white">
                <Share2 size={14} />
              </button>
            )}
            <button onClick={() => deletePhoto.mutate(photo.id)}
              className="p-1.5 rounded-full bg-white/20 hover:bg-red-500/80 transition text-white ml-auto">
              <Trash2 size={14} />
            </button>
          </div>
        </div>
      ))}
    </div>
  )
}
