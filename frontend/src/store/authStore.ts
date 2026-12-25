import { create } from 'zustand'

export type AuthUser = {
  id: number
  email: string
  fullName: string
  roles: string[]
}

type AuthState = {
  user: AuthUser | null
  accessToken: string | null
  refreshToken: string | null
  setSession: (accessToken: string, refreshToken: string, user: AuthUser) => void
  clearSession: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  accessToken: localStorage.getItem('parking_access_token'),
  refreshToken: localStorage.getItem('parking_refresh_token'),
  setSession: (accessToken, refreshToken, user) => {
    localStorage.setItem('parking_access_token', accessToken)
    localStorage.setItem('parking_refresh_token', refreshToken)
    set({ accessToken, refreshToken, user })
  },
  clearSession: () => {
    localStorage.removeItem('parking_access_token')
    localStorage.removeItem('parking_refresh_token')
    set({ accessToken: null, refreshToken: null, user: null })
  },
}))
