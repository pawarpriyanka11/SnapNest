export type Role = 'SUPER_ADMIN' | 'ADMIN' | 'USER'
export type UserStatus = 'ACTIVE' | 'DISABLED' | 'PENDING'

export interface User {
  id: number
  firstName: string
  lastName: string
  email: string
  role: Role
  status: UserStatus
  storageUsed: number
  storageQuota: number
  createdAt: string
}

export interface Photo {
  id: number
  albumId: number | null
  fileName: string
  originalName: string
  contentType: string
  fileSize: number
  fileUrl: string
  isFavorite: boolean
  uploadDate: string
}

export interface Album {
  id: number
  name: string
  description: string | null
  coverPhotoId: number | null
  photoCount: number
  createdAt: string
  updatedAt: string
}

export interface SharedLink {
  id: number
  photoId: number
  token: string
  shareUrl: string
  expiryDate: string | null
  isActive: boolean
  createdAt: string
}

export interface TokenResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  user: User
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface PlatformStats {
  totalUsers: number
  activeUsers: number
  totalPhotos: number
  totalAlbums: number
  totalStorageUsed: number
}
