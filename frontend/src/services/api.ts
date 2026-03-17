import axios, { AxiosError } from 'axios'
import type { ApiError } from '@/types'

// ============================================================
// Instancia de Axios — base configurada para el backend RDAM
// ============================================================

const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL ?? '/api',
    headers: { 'Content-Type': 'application/json' },
    timeout: 15000,
})

// ======================== REQUEST INTERCEPTOR ========================
// Agrega el token JWT en cada request automáticamente
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('rdam_token')
    if (token) {
        config.headers.Authorization = `Bearer ${token}`
    }
    return config
})

// ======================== RESPONSE INTERCEPTOR ========================
// Auto-logout si el servidor responde 401 (token expirado / inválido)
api.interceptors.response.use(
    (response) => response,
    (error: AxiosError<ApiError>) => {
        const isLoginRequest = error.config?.url?.includes('/auth/login')

        if (error.response?.status === 401 && !isLoginRequest) {
            localStorage.removeItem('rdam_token')
            localStorage.removeItem('rdam_user')
            // Redirigir a login sin romper el historial
            window.location.href = '/login'
        }
        return Promise.reject(error)
    }
)

export default api
