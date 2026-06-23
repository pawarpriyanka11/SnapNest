'use client'
import { useState } from 'react'
import { useAlbums, useCreateAlbum } from '@/hooks/useSnapNest'
import AlbumCard from '@/components/AlbumCard'
import { Plus, X } from 'lucide-react'

export default function AlbumsPage() {
  const { data, isLoading } = useAlbums()
  const createAlbum = useCreateAlbum()
  const [showForm, setShowForm] = useState(false)
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault()
    await createAlbum.mutateAsync({ name, description })
    setName('')
    setDescription('')
    setShowForm(false)
  }

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-semibold">Albums</h1>
        <button onClick={() => setShowForm(v => !v)} className="btn-primary flex items-center gap-2">
          {showForm ? <X size={16} /> : <Plus size={16} />}
          {showForm ? 'Cancel' : 'New Album'}
        </button>
      </div>

      {showForm && (
        <div className="card p-5 max-w-md">
          <form onSubmit={handleCreate} className="space-y-3">
            <div>
              <label className="block text-sm font-medium mb-1">Name</label>
              <input className="input" value={name} onChange={e => setName(e.target.value)} required />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">Description</label>
              <input className="input" value={description} onChange={e => setDescription(e.target.value)} />
            </div>
            <button type="submit" className="btn-primary" disabled={createAlbum.isPending}>
              {createAlbum.isPending ? 'Creating...' : 'Create Album'}
            </button>
          </form>
        </div>
      )}

      {isLoading ? (
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-4">
          {Array.from({ length: 8 }).map((_, i) => (
            <div key={i} className="skeleton h-48 rounded-xl" />
          ))}
        </div>
      ) : data?.content.length === 0 ? (
        <div className="text-center py-24 text-slate-400">No albums yet. Create your first album!</div>
      ) : (
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-4">
          {data?.content.map(album => <AlbumCard key={album.id} album={album} />)}
        </div>
      )}
    </div>
  )
}
