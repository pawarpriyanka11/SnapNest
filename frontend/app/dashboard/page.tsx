'use client'
import { useState } from 'react'
import { usePhotos } from '@/hooks/useSnapNest'
import PhotoGrid from '@/components/PhotoGrid'
import SearchBar from '@/components/SearchBar'
import UploadComponent from '@/components/UploadComponent'
import { photoService } from '@/services/photoService'
import { Photo } from '@/types'
import { Plus, X } from 'lucide-react'
import { shareService } from '@/services/albumService'
import toast from 'react-hot-toast'

export default function DashboardPage() {
  const [page, setPage] = useState(0)
  const [showUpload, setShowUpload] = useState(false)
  const [searchResults, setSearchResults] = useState<Photo[] | null>(null)
  const { data, isLoading } = usePhotos(page)

  const handleSearch = async (q: string) => {
    if (!q.trim()) { setSearchResults(null); return }
    const res = await photoService.search({ filename: q })
    setSearchResults(res.content)
  }

  const handleShare = async (photo: Photo) => {
    try {
      const link = await shareService.create(photo.id)
      await navigator.clipboard.writeText(link.shareUrl)
      toast.success('Share link copied to clipboard!')
    } catch { toast.error('Failed to create share link') }
  }

  const photos = searchResults ?? data?.content ?? []

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between gap-4 flex-wrap">
        <h1 className="text-xl font-semibold">Photos</h1>
        <div className="flex items-center gap-3">
          <SearchBar onSearch={handleSearch} />
          <button onClick={() => setShowUpload(v => !v)} className="btn-primary flex items-center gap-2">
            {showUpload ? <X size={16} /> : <Plus size={16} />}
            {showUpload ? 'Close' : 'Upload'}
          </button>
        </div>
      </div>

      {showUpload && (
        <div className="card p-5">
          <UploadComponent onDone={() => setShowUpload(false)} />
        </div>
      )}

      <PhotoGrid photos={photos} loading={isLoading} onShare={handleShare} />

      {data && data.totalPages > 1 && !searchResults && (
        <div className="flex justify-center gap-2 pt-4">
          <button onClick={() => setPage(p => p - 1)} disabled={page === 0} className="btn-secondary">Prev</button>
          <span className="px-3 py-2 text-sm text-slate-500">{page + 1} / {data.totalPages}</span>
          <button onClick={() => setPage(p => p + 1)} disabled={data.last} className="btn-secondary">Next</button>
        </div>
      )}
    </div>
  )
}
