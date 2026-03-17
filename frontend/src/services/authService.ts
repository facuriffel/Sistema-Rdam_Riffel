import api from './api'
import type { LoginRequest, LoginResponse, RegistroRequest, Usuario } from '@/types'

const AUTH_BASE = '/auth'

const authService = {
    async login(data: LoginRequest): Promise<LoginResponse> {
        const res = await api.post<LoginResponse>(`${AUTH_BASE}/login`, data)
        return res.data
    },

    async solicitarOtp(data: { email: string }): Promise<void> {
        await api.post(`${AUTH_BASE}/login/solicitar-otp`, data)
    },

    async validarOtp(data: { email: string; otp: string }): Promise<LoginResponse> {
        const res = await api.post<LoginResponse>(`${AUTH_BASE}/login/validar-otp`, data)
        return res.data
    },

    async registrarCiudadano(data: RegistroRequest): Promise<void> {
        await api.post(`${AUTH_BASE}/registro-ciudadano`, data)
    },

    async recuperarPassword(email: string): Promise<void> {
        await api.post(`${AUTH_BASE}/recuperar-password`, null, { params: { email } })
    },

    async resetearPassword(token: string, nuevaPassword: string): Promise<void> {
        await api.post(`${AUTH_BASE}/resetear-password`, null, { params: { token, nuevaPassword } })
    },

    async me(): Promise<Usuario> {
        const res = await api.get<Usuario>(`${AUTH_BASE}/me`)
        return res.data
    },
}

export default authService
