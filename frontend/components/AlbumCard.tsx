'use client'
import Link from 'next/link'
import { BookImage, Trash2 } from 'lucide-react'
import { Album } from '@/types'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { albumService } from '@/services/albumService'
import toast from 'react-hot-toast'

interface Props { album: Album }

export default function AlbumCard({ album }: Props) {
  const qc = useQueryClient()
  const del = useMutation({
    mutationFn: () => albumService.delete(album.id),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['albums'] }); toast.success('Album deleted') },
  })

  return (
    <div className="card p-4 flex flex-col gap-3 hover:shadow-md transition-shadow">
      <div className="aspect-video bg-slate-100 dark:bg-slate-700 rounded-lg flex items-center justify-center">
        <BookImage size={32} className="text-slate-400" />
      </div>
      <div className="flex items-start justify-between gap-2">
        <div className="min-w-0">
          <Link href={`/albums/${album.id}`} className="font-medium truncate block hover:text-primary-600">
            {album.name}
          </Link>
          <p className="text-xs text-slate-500">{album.photoCount} photos</p>
        </div>
        <button onClick={() => del.mutate()} className="text-slate-400 hover:text-red-500 shrink-0 p-1">
          <Trash2 size={15} />
        </button>
      </div>
    </div>
  )
}
