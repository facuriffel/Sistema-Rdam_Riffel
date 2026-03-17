import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '@/hooks/useAuth'

const ROL_LABEL: Record<string, string> = {
  CIUDADANO: 'Ciudadano',
  REVISOR: 'Revisor',
  ADMIN: 'Administrador',
}

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <nav className="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-gray-100 shadow-sm transition-all duration-300">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          {/* Logo */}
          <div className="flex items-center gap-3">
            <div className="flex items-center justify-center w-9 h-9 bg-primary-700 rounded-lg">
              <svg className="w-5 h-5 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                  d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
              </svg>
            </div>
            <span className="text-lg font-bold text-gray-800">RDAM</span>
          </div>

          {/* Nav links */}
          <div className="flex items-center gap-6 text-sm font-medium">
            {user?.rol === 'CIUDADANO' && (
              <>
                <Link to="/mis-solicitudes" className="text-gray-600 hover:text-primary-700 transition-colors">
                  Mis Solicitudes
                </Link>
                <Link to="/solicitudes/nueva" className="text-gray-600 hover:text-primary-700 transition-colors">
                  Nueva Solicitud
                </Link>
              </>
            )}
            {(user?.rol === 'REVISOR' || user?.rol === 'ADMIN') && (
              <Link to="/dashboard" className="text-gray-600 hover:text-primary-700 transition-colors">
                Dashboard
              </Link>
            )}
            {user?.rol === 'ADMIN' && (
              <Link to="/admin/usuarios" className="text-gray-600 hover:text-primary-700 transition-colors">
                Usuarios
              </Link>
            )}
          </div>

          {/* User info + logout */}
          <div className="flex items-center gap-4">
            <div className="text-right">
              <p className="text-sm font-medium text-gray-800">
                {user?.nombre} {user?.apellido}
              </p>
              <p className="text-xs text-gray-500">{ROL_LABEL[user?.rol ?? ''] ?? user?.rol}</p>
            </div>
            <button
              onClick={handleLogout}
              className="text-sm text-gray-500 hover:text-red-600 transition-colors border border-gray-200 rounded-lg px-3 py-1.5 hover:border-red-200 hover:bg-red-50"
            >
              Cerrar sesión
            </button>
          </div>
        </div>
      </div>
    </nav>
  )
}
