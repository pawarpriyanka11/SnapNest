import axios from 'axios'
import Image from 'next/image'

async function getSharedPhotoUrl(token: string): Promise<string | null> {
  try {
    const { data } = await axios.get(
      `${process.env.NEXT_PUBLIC_API_URL}/shared/${token}`
    )
    return data
  } catch {
    return null
  }
}

export default async function SharedPhotoPage({ params }: { params: { token: string } }) {
  const url = await getSharedPhotoUrl(params.token)

  if (!url) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-slate-700 dark:text-slate-200">Link not found</h1>
          <p className="text-slate-400 mt-2">This link may have expired or been revoked.</p>
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen flex flex-col items-center justify-center bg-slate-900 p-4">
      <div className="text-center mb-4">
        <span className="text-white font-bold text-xl">SnapNest</span>
      </div>
      <div className="relative w-full max-w-3xl aspect-video rounded-xl overflow-hidden">
        <Image src={url} alt="Shared photo" fill className="object-contain" />
      </div>
    </div>
  )
}
