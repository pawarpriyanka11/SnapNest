'use client'
import { useState } from 'react'
import { useAdminStats, useAdminUsers } from '@/hooks/useSnapNest'
import { adminService } from '@/services/albumService'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Users, Image, HardDrive, Activity, UserX, Trash2 } from 'lucide-react'
import { formatBytes } from '@/utils'
import { User } from '@/types'
import toast from 'react-hot-toast'

function StatCard({ label, value, icon: Icon }: { label: string; value: string | number; icon: any }) {
  return (
    <div className="card p-5 flex items-center gap-4">
      <div className="p-3 bg-primary-50 dark:bg-primary-900/30 rounded-xl">
        <Icon size={22} className="text-primary-600" />
      </div>
      <div>
        <p className="text-2xl font-bold">{value}</p>
        <p className="text-sm text-slate-500">{label}</p>
      </div>
    </div>
  )
}

export default function AdminPage() {
  const { data: stats } = useAdminStats()
  const [page, setPage] = useState(0)
  const { data: users, isLoading } = useAdminUsers(page)
  const qc = useQueryClient()

  const disable = useMutation({
    mutationFn: (id: number) => adminService.disableUser(id),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin', 'users'] }); toast.success('User disabled') },
  })

  const remove = useMutation({
    mutationFn: (id: number) => adminService.deleteUser(id),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin', 'users'] }); toast.success('User deleted') },
  })

  return (
    <div className="space-y-6">
      <h1 className="text-xl font-semibold">Admin Dashboard</h1>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <StatCard label="Total Users" value={stats?.totalUsers ?? '—'} icon={Users} />
        <StatCard label="Active Users" value={stats?.activeUsers ?? '—'} icon={Activity} />
        <StatCard label="Total Photos" value={stats?.totalPhotos ?? '—'} icon={Image} />
        <StatCard label="Storage Used" value={stats ? formatBytes(stats.totalStorageUsed) : '—'} icon={HardDrive} />
      </div>

      <div className="card overflow-hidden">
        <div className="p-4 border-b border-slate-200 dark:border-slate-700 font-medium">Users</div>
        {isLoading ? (
          <div className="p-4 space-y-3">{Array.from({ length: 5 }).map((_, i) => <div key={i} className="skeleton h-10 rounded" />)}</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-slate-800 text-slate-500 text-xs uppercase">
                <tr>
                  {['Name', 'Email', 'Role', 'Status', 'Storage', 'Actions'].map(h => (
                    <th key={h} className="text-left px-4 py-3 font-medium">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-700">
                {users?.content.map((u: User) => (
                  <tr key={u.id} className="hover:bg-slate-50 dark:hover:bg-slate-800/50">
                    <td className="px-4 py-3 font-medium">{u.firstName} {u.lastName}</td>
                    <td className="px-4 py-3 text-slate-500">{u.email}</td>
                    <td className="px-4 py-3">
                      <span className="px-2 py-0.5 rounded-full text-xs bg-primary-100 dark:bg-primary-900/30 text-primary-700 dark:text-primary-300">
                        {u.role}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <span className={`px-2 py-0.5 rounded-full text-xs ${u.status === 'ACTIVE' ? 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400' : 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400'}`}>
                        {u.status}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-slate-500">{formatBytes(u.storageUsed)}</td>
                    <td className="px-4 py-3 flex gap-2">
                      <button onClick={() => disable.mutate(u.id)} title="Disable"
                        className="p-1.5 text-slate-400 hover:text-orange-500 rounded">
                        <UserX size={15} />
                      </button>
                      <button onClick={() => remove.mutate(u.id)} title="Delete"
                        className="p-1.5 text-slate-400 hover:text-red-500 rounded">
                        <Trash2 size={15} />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {users && users.totalPages > 1 && (
          <div className="flex justify-center gap-2 p-4">
            <button onClick={() => setPage(p => p - 1)} disabled={page === 0} className="btn-secondary text-sm">Prev</button>
            <span className="px-3 py-2 text-sm text-slate-500">{page + 1} / {users.totalPages}</span>
            <button onClick={() => setPage(p => p + 1)} disabled={users.last} className="btn-secondary text-sm">Next</button>
          </div>
        )}
      </div>
    </div>
  )
}
