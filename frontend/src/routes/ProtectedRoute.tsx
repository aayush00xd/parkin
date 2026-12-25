import type { ReactNode } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuthStore } from '../store/authStore'

export function ProtectedRoute({ children, roles }: { children: ReactNode; roles?: string[] }) {
  const { accessToken, user } = useAuthStore()
  if (!accessToken) return <Navigate to="/auth" replace />
  if (roles && !roles.some((role) => user?.roles.includes(role))) return <Navigate to="/unauthorized" replace />
  return <>{children}</>
}
