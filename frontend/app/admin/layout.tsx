'use client'
import { useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { useAuth } from '@/contexts/AuthContext'
import Navbar from '@/components/Navbar'

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  const { user, loading } = useAuth()
  const router = useRouter()

  useEffect(() => {
    if (!loading) {
      if (!user) router.replace('/login')
      else if (user.role === 'USER') router.replace('/dashboard')
    }
  }, [user, loading, router])

  if (loading || !user || user.role === 'USER') return null

  return (
    <div className="flex flex-col h-screen">
      <Navbar />
      <main className="flex-1 overflow-y-auto p-6 max-w-6xl mx-auto w-full">{children}</main>
    </div>
  )
}
