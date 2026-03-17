import { createContext, useContext, useState, useCallback, type ReactNode } from 'react'
import type { LoginRequest, LoginResponse, RegistroRequest, Usuario } from '@/types'
import authService from '@/services/authService'

// ============================================================
// AuthContext — gestión de sesión global
// ============================================================

interface AuthContextType {
  user: Usuario | null
  token: string | null
  isAuthenticated: boolean
  isLoading: boolean
  login: (data: LoginRequest) => Promise<LoginResponse>
  solicitarOtp: (email: string) => Promise<void>
  validarOtp: (email: string, otp: string) => Promise<LoginResponse>
  logout: () => void
  register: (data: RegistroRequest) => Promise<void>
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

const TOKEN_KEY = 'rdam_token'
const USER_KEY  = 'rdam_user'

// Hidrata estado inicial desde localStorage
const getStoredUser  = (): Usuario | null => {
  try { return JSON.parse(localStorage.getItem(USER_KEY) ?? 'null') }
  catch { return null }
}
const getStoredToken = (): string | null => localStorage.getItem(TOKEN_KEY)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user,      setUser]      = useState<Usuario | null>(getStoredUser)
  const [token,     setToken]     = useState<string | null>(getStoredToken)
  const [isLoading, setIsLoading] = useState(false)

  const login = useCallback(async (data: LoginRequest): Promise<LoginResponse> => {
    setIsLoading(true)
    try {
      const response = await authService.login(data)

      // Construir objeto Usuario desde la respuesta de login
      const usuario: Usuario = {
        id:                  0,    // se actualiza con /auth/me si hace falta
        email:               response.email,
        nombre:              response.nombre,
        apellido:            response.apellido,
        rol:                 response.rol,
        activo:              true,
        debeCambiarPassword: response.debeCambiarPassword,
      }

      localStorage.setItem(TOKEN_KEY, response.token)
      localStorage.setItem(USER_KEY, JSON.stringify(usuario))
      setToken(response.token)
      setUser(usuario)

      return response
    } finally {
      setIsLoading(false)
    }
  }, [])

  const solicitarOtp = useCallback(async (email: string): Promise<void> => {
    setIsLoading(true)
    try {
      await authService.solicitarOtp({ email })
    } finally {
      setIsLoading(false)
    }
  }, [])

  const validarOtp = useCallback(async (email: string, otp: string): Promise<LoginResponse> => {
    setIsLoading(true)
    try {
      const response = await authService.validarOtp({ email, otp })

      const usuario: Usuario = {
        id:                  0,    // se actualiza con /auth/me si hace falta
        email:               response.email,
        nombre:              response.nombre,
        apellido:            response.apellido,
        rol:                 response.rol,
        activo:              true,
        debeCambiarPassword: response.debeCambiarPassword,
      }

      localStorage.setItem(TOKEN_KEY, response.token)
      localStorage.setItem(USER_KEY, JSON.stringify(usuario))
      setToken(response.token)
      setUser(usuario)

      return response
    } finally {
      setIsLoading(false)
    }
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    setToken(null)
    setUser(null)
  }, [])

  const register = useCallback(async (data: RegistroRequest): Promise<void> => {
    await authService.registrarCiudadano(data)
  }, [])

  return (
    <AuthContext.Provider value={{
      user,
      token,
      isAuthenticated: !!token && !!user,
      isLoading,
      login,
      solicitarOtp,
      validarOtp,
      logout,
      register,
    }}>
      {children}
    </AuthContext.Provider>
  )
}

// Hook de acceso — lanza error si se usa fuera del Provider
export function useAuthContext(): AuthContextType {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuthContext debe usarse dentro de <AuthProvider>')
  return ctx
}

export { AuthContext }
