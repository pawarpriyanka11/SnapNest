'use client'
import Link from 'next/link'
import { usePathname } from 'next/navigation'
import { Image, BookImage, Heart, Share2, HardDrive } from 'lucide-react'
import { useAuth } from '@/contexts/AuthContext'
import { formatBytes, storagePercent } from '@/utils'
import { cn } from '@/utils'

const links = [
  { href: '/dashboard', label: 'Photos', icon: Image },
  { href: '/albums', label: 'Albums', icon: BookImage },
  { href: '/dashboard/favorites', label: 'Favorites', icon: Heart },
  { href: '/shared', label: 'Shared', icon: Share2 },
]

export default function Sidebar() {
  const pathname = usePathname()
  const { user } = useAuth()

  return (
    <aside className="w-56 shrink-0 border-r border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 flex flex-col py-4 px-3 gap-1">
      {links.map(({ href, label, icon: Icon }) => (
        <Link key={href} href={href}
          className={cn('flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors',
            pathname === href
              ? 'bg-primary-50 dark:bg-primary-900/30 text-primary-700 dark:text-primary-400'
              : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800')}>
          <Icon size={18} /> {label}
        </Link>
      ))}
      {user && (
        <div className="mt-auto px-3 pt-4 border-t border-slate-200 dark:border-slate-700">
          <div className="flex items-center gap-2 text-xs text-slate-500 mb-1">
            <HardDrive size={14} />
            <span>{formatBytes(user.storageUsed)} / {formatBytes(user.storageQuota)}</span>
          </div>
          <div className="w-full h-1.5 bg-slate-200 dark:bg-slate-700 rounded-full overflow-hidden">
            <div className="h-full bg-primary-500 rounded-full transition-all"
              style={{ width: `${storagePercent(user.storageUsed, user.storageQuota)}%` }} />
          </div>
        </div>
      )}
    </aside>
  )
}
