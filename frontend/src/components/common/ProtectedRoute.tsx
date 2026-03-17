import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '@/hooks/useAuth'
import type { Rol } from '@/types'

interface Props {
  roles?: Rol[]
}

/**
 * Ruta protegida con tres niveles de control:
 * 1. Si no autenticado → redirige a /login
 * 2. Si debe cambiar contraseña → redirige a /cambiar-password (obligatorio)
 * 3. Si rol no permitido → redirige a la home del rol correspondiente
 */
export default function ProtectedRoute({ roles }: Props) {
  const { isAuthenticated, user } = useAuth()

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }

  // Revisores/admins con contraseña temporal deben cambiarla primero
  if (user?.debeCambiarPassword && window.location.pathname !== '/cambiar-password') {
    return <Navigate to="/cambiar-password" replace />
  }

  if (roles && user && !roles.includes(user.rol)) {
    const home = user.rol === 'CIUDADANO' ? '/mis-solicitudes' : '/dashboard'
    return <Navigate to={home} replace />
  }

  return <Outlet />
}
