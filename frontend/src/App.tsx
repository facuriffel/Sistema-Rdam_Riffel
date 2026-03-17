import { Routes, Route, Navigate } from 'react-router-dom'
import { useAuth } from '@/hooks/useAuth'
import ProtectedRoute from '@/components/common/ProtectedRoute'

// Páginas públicas
import Login          from '@/pages/Login'
import Registro       from '@/pages/Registro'
import CambiarPassword from '@/pages/CambiarPassword'

// Ciudadano
import MisSolicitudes   from '@/pages/ciudadano/MisSolicitudes'
import NuevaSolicitud   from '@/pages/ciudadano/NuevaSolicitud'
import DetalleSolicitud from '@/pages/ciudadano/DetalleSolicitud'
import PagoExitoso      from '@/pages/ciudadano/PagoExitoso'
import PagoError        from '@/pages/ciudadano/PagoError'

// Interno (Revisor / Admin)
import Dashboard       from '@/pages/interno/Dashboard'
import GestionUsuarios from '@/pages/interno/GestionUsuarios'

export default function App() {
  const { user, isAuthenticated } = useAuth()

  const homeRoute = () => {
    if (!isAuthenticated) return '/login'
    if (user?.rol === 'CIUDADANO') return '/mis-solicitudes'
    return '/dashboard'
  }

  return (
    <Routes>
      {/* ── Rutas públicas ── */}
      <Route path="/login"    element={<Login />} />
      <Route path="/registro" element={<Registro />} />

      {/* ── Cambio de contraseña obligatorio (requiere auth, sin restricción de rol) ── */}
      <Route element={<ProtectedRoute />}>
        <Route path="/cambiar-password" element={<CambiarPassword />} />
      </Route>

      {/* ── Ciudadano ── */}
      <Route element={<ProtectedRoute roles={['CIUDADANO']} />}>
        <Route path="/mis-solicitudes"   element={<MisSolicitudes />} />
        <Route path="/solicitudes/nueva" element={<NuevaSolicitud />} />
      </Route>

      {/* ── Compartido (todos los roles logueados) ── */}
      <Route element={<ProtectedRoute roles={['CIUDADANO', 'REVISOR', 'ADMIN']} />}>
        <Route path="/solicitudes/:id" element={<DetalleSolicitud />} />
      </Route>

      {/* ── Resultados de pago (PlusPagos redirige aquí con /solicitud/:id singular) ── */}
      <Route element={<ProtectedRoute roles={['CIUDADANO', 'REVISOR', 'ADMIN']} />}>
        <Route path="/solicitud/:id/pago-exitoso" element={<PagoExitoso />} />
        <Route path="/solicitud/:id/pago-error"   element={<PagoError />} />
      </Route>

      {/* ── Interno (Revisor + Admin) ── */}
      <Route element={<ProtectedRoute roles={['REVISOR', 'ADMIN']} />}>
        <Route path="/dashboard" element={<Dashboard />} />
      </Route>

      {/* ── Solo Admin ── */}
      <Route element={<ProtectedRoute roles={['ADMIN']} />}>
        <Route path="/admin/usuarios" element={<GestionUsuarios />} />
      </Route>

      {/* ── Redirecciones ── */}
      <Route path="/"  element={<Navigate to={homeRoute()} replace />} />
      <Route path="*"  element={<Navigate to={homeRoute()} replace />} />
    </Routes>
  )
}
