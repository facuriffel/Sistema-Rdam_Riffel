import api from './api'
import type { Usuario } from '@/types'

const BASE = '/usuarios'

export interface CambiarPasswordRequest {
    passwordActual: string
    passwordNuevo: string
}

export interface CrearRevisorRequest {
    nombre: string
    apellido: string
    email: string
    passwordTemporal: string
}

const usuarioService = {
    async me(): Promise<Usuario> {
        const res = await api.get<Usuario>(`${BASE}/me`)
        return res.data
    },

    async cambiarPassword(data: CambiarPasswordRequest): Promise<void> {
        await api.patch(`${BASE}/me/cambiar-password`, data)
    },

    async listar(): Promise<Usuario[]> {
        const res = await api.get<Usuario[]>(BASE)
        return res.data
    },

    async crear(data: CrearRevisorRequest): Promise<Usuario> {
        const res = await api.post<Usuario>(`${BASE}/revisor`, data)
        return res.data
    },

    async activar(id: number): Promise<Usuario> {
        const res = await api.patch<Usuario>(`${BASE}/${id}/activar`)
        return res.data
    },

    async desactivar(id: number): Promise<Usuario> {
        const res = await api.patch<Usuario>(`${BASE}/${id}/desactivar`)
        return res.data
    },
}

export default usuarioService
