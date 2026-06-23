'use client'
import { useQuery } from '@tanstack/react-query'
import { albumService } from '@/services/albumService'
import { photoService } from '@/services/photoService'
import PhotoGrid from '@/components/PhotoGrid'
import UploadComponent from '@/components/UploadComponent'
import { useState } from 'react'
import { Plus, X, ArrowLeft } from 'lucide-react'
import Link from 'next/link'

export default function AlbumDetailPage({ params }: { params: { id: string } }) {
  const albumId = Number(params.id)
  const [showUpload, setShowUpload] = useState(false)

  const { data: album } = useQuery({
    queryKey: ['album', albumId],
    queryFn: () => albumService.getAlbum(albumId),
  })

  const { data: photos, isLoading } = useQuery({
    queryKey: ['photos', 'album', albumId],
    queryFn: () => photoService.search({ albumId }),
  })

  return (
    <div className="space-y-5">
      <div className="flex items-center gap-3">
        <Link href="/albums" className="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800">
          <ArrowLeft size={18} />
        </Link>
        <h1 className="text-xl font-semibold">{album?.name ?? 'Album'}</h1>
        <div className="flex-1" />
        <button onClick={() => setShowUpload(v => !v)} className="btn-primary flex items-center gap-2">
          {showUpload ? <X size={16} /> : <Plus size={16} />}
          {showUpload ? 'Close' : 'Upload'}
        </button>
      </div>

      {showUpload && (
        <div className="card p-5">
          <UploadComponent albumId={albumId} onDone={() => setShowUpload(false)} />
        </div>
      )}

      <PhotoGrid photos={photos?.content ?? []} loading={isLoading} />
    </div>
  )
}
