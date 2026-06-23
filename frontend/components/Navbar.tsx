'use client'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useAuth } from '@/contexts/AuthContext'
import { Camera, LogOut, Settings, Moon, Sun } from 'lucide-react'
import { useState, useEffect } from 'react'

export default function Navbar() {
  const { user, logout } = useAuth()
  const router = useRouter()
  const [dark, setDark] = useState(false)

  useEffect(() => {
    const saved = localStorage.getItem('theme')
    if (saved === 'dark') { document.documentElement.classList.add('dark'); setDark(true) }
  }, [])

  const toggleDark = () => {
    const next = !dark
    setDark(next)
    document.documentElement.classList.toggle('dark', next)
    localStorage.setItem('theme', next ? 'dark' : 'light')
  }

  const handleLogout = async () => {
    await logout()
    router.push('/login')
  }

  return (
    <nav className="h-14 border-b border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 flex items-center px-4 gap-4 sticky top-0 z-50">
      <Link href="/dashboard" className="flex items-center gap-2 font-bold text-primary-600 text-lg">
        <Camera size={22} /> SnapNest
      </Link>
      <div className="flex-1" />
      <button onClick={toggleDark} className="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800">
        {dark ? <Sun size={18} /> : <Moon size={18} />}
      </button>
      {user?.role !== 'USER' && (
        <Link href="/admin" className="text-sm text-slate-600 dark:text-slate-300 hover:text-primary-600">
          Admin
        </Link>
      )}
      <span className="text-sm text-slate-600 dark:text-slate-300">{user?.firstName}</span>
      <button onClick={handleLogout} className="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 text-slate-500">
        <LogOut size={18} />
      </button>
    </nav>
  )
}
