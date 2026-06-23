'use client'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { shareService } from '@/services/albumService'
import { SharedLink } from '@/types'
import { Copy, Trash2, Clock } from 'lucide-react'
import { formatDate } from '@/utils'
import toast from 'react-hot-toast'

export default function SharedPage() {
  const qc = useQueryClient()
  const { data: links, isLoading } = useQuery({
    queryKey: ['shared-links'],
    queryFn: shareService.getMyLinks,
  })

  const revoke = useMutation({
    mutationFn: shareService.revoke,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['shared-links'] }); toast.success('Link revoked') },
  })

  const copyLink = (url: string) => {
    navigator.clipboard.writeText(url)
    toast.success('Copied to clipboard')
  }

  return (
    <div className="space-y-5">
      <h1 className="text-xl font-semibold">Shared Links</h1>

      {isLoading ? (
        <div className="space-y-3">{Array.from({ length: 4 }).map((_, i) => <div key={i} className="skeleton h-16 rounded-lg" />)}</div>
      ) : !links?.length ? (
        <div className="text-center py-24 text-slate-400">No shared links yet.</div>
      ) : (
        <div className="space-y-3">
          {links.map((link: SharedLink) => (
            <div key={link.id} className="card p-4 flex items-center gap-4">
              <div className="flex-1 min-w-0">
                <p className="text-sm font-mono truncate text-slate-600 dark:text-slate-300">{link.shareUrl}</p>
                <div className="flex items-center gap-2 mt-1 text-xs text-slate-400">
                  <Clock size={12} />
                  {link.expiryDate ? `Expires ${formatDate(link.expiryDate)}` : 'No expiry'}
                </div>
              </div>
              <button onClick={() => copyLink(link.shareUrl)} className="btn-secondary flex items-center gap-1 text-sm">
                <Copy size={14} /> Copy
              </button>
              <button onClick={() => revoke.mutate(link.id)} className="text-slate-400 hover:text-red-500 p-1">
                <Trash2 size={16} />
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
