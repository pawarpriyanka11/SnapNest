'use client'
import { useFavorites } from '@/hooks/useSnapNest'
import PhotoGrid from '@/components/PhotoGrid'

export default function FavoritesPage() {
  const { data, isLoading } = useFavorites()
  return (
    <div className="space-y-5">
      <h1 className="text-xl font-semibold">Favorites</h1>
      <PhotoGrid photos={data?.content ?? []} loading={isLoading} />
    </div>
  )
}
