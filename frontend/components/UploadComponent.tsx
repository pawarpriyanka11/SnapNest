'use client'
import { useCallback, useState } from 'react'
import { useDropzone } from 'react-dropzone'
import { Upload, X, CheckCircle } from 'lucide-react'
import { photoService } from '@/services/photoService'
import { useQueryClient } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import { cn } from '@/utils'

interface Props { albumId?: number; onDone?: () => void }

interface FileItem { file: File; status: 'pending' | 'uploading' | 'done' | 'error' }

export default function UploadComponent({ albumId, onDone }: Props) {
  const [files, setFiles] = useState<FileItem[]>([])
  const [uploading, setUploading] = useState(false)
  const qc = useQueryClient()

  const onDrop = useCallback((accepted: File[]) => {
    setFiles(prev => [...prev, ...accepted.map(f => ({ file: f, status: 'pending' as const }))])
  }, [])

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: { 'image/*': [], 'video/*': [] },
    maxSize: 52_428_800,
  })

  const uploadAll = async () => {
    setUploading(true)
    for (let i = 0; i < files.length; i++) {
      if (files[i].status !== 'pending') continue
      setFiles(f => f.map((item, idx) => idx === i ? { ...item, status: 'uploading' } : item))
      try {
        await photoService.upload(files[i].file, albumId)
        setFiles(f => f.map((item, idx) => idx === i ? { ...item, status: 'done' } : item))
      } catch {
        setFiles(f => f.map((item, idx) => idx === i ? { ...item, status: 'error' } : item))
        toast.error(`Failed to upload ${files[i].file.name}`)
      }
    }
    qc.invalidateQueries({ queryKey: ['photos'] })
    setUploading(false)
    onDone?.()
  }

  const remove = (i: number) => setFiles(f => f.filter((_, idx) => idx !== i))

  return (
    <div className="space-y-4">
      <div {...getRootProps()} className={cn(
        'border-2 border-dashed rounded-xl p-10 text-center cursor-pointer transition-colors',
        isDragActive ? 'border-primary-500 bg-primary-50 dark:bg-primary-900/20' : 'border-slate-300 dark:border-slate-600 hover:border-primary-400')}>
        <input {...getInputProps()} />
        <Upload className="mx-auto mb-3 text-slate-400" size={32} />
        <p className="text-slate-600 dark:text-slate-300 font-medium">
          {isDragActive ? 'Drop files here' : 'Drag & drop or click to select'}
        </p>
        <p className="text-xs text-slate-400 mt-1">Images and videos up to 50MB</p>
      </div>

      {files.length > 0 && (
        <div className="space-y-2 max-h-48 overflow-y-auto">
          {files.map((item, i) => (
            <div key={i} className="flex items-center gap-3 text-sm p-2 rounded-lg bg-slate-50 dark:bg-slate-800">
              <span className="flex-1 truncate">{item.file.name}</span>
              {item.status === 'done' && <CheckCircle size={16} className="text-green-500 shrink-0" />}
              {item.status === 'error' && <span className="text-red-500 text-xs shrink-0">Error</span>}
              {item.status === 'uploading' && <span className="text-primary-500 text-xs shrink-0">Uploading...</span>}
              {item.status === 'pending' && (
                <button onClick={() => remove(i)} className="text-slate-400 hover:text-red-500 shrink-0">
                  <X size={14} />
                </button>
              )}
            </div>
          ))}
        </div>
      )}

      {files.some(f => f.status === 'pending') && (
        <button onClick={uploadAll} disabled={uploading} className="btn-primary w-full">
          {uploading ? 'Uploading...' : `Upload ${files.filter(f => f.status === 'pending').length} file(s)`}
        </button>
      )}
    </div>
  )
}
