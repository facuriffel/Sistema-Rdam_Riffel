import api from './api'
import type { Solicitud, Page, TipoCertificado } from '@/types'

const BASE = '/solicitudes'

const solicitudService = {
    // ======================== CIUDADANO ========================

    async crear(tipoCertificadoId: number): Promise<Solicitud> {
        const res = await api.post<Solicitud>(BASE, { tipoCertificadoId })
        return res.data
    },

    async misSolicitudes(page = 0, size = 10): Promise<Page<Solicitud>> {
        const res = await api.get<Page<Solicitud>>(`${BASE}/mis-solicitudes`, {
            params: { page, size, sort: 'createdAt,desc' },
        })
        return res.data
    },

    async getById(id: number): Promise<Solicitud> {
        const res = await api.get<Solicitud>(`${BASE}/${id}`)
        return res.data
    },

    async subirDocumentos(solicitudId: number, archivos: File[]): Promise<void> {
        const form = new FormData()
        archivos.forEach((f) => form.append('archivos', f))
        await api.post(`${BASE}/${solicitudId}/documentos`, form, {
            headers: { 'Content-Type': 'multipart/form-data' },
        })
    },

    async iniciarPago(id: number): Promise<string> {
        const res = await api.post<string>(`${BASE}/${id}/iniciar-pago`)
        return res.data
    },

    // ======================== INTERNO ========================

    async dashboard(params: {
        estado?: string
        cuil?: string
        numero?: string
        fechaDesde?: string
        fechaHasta?: string
        page?: number
        size?: number
    }): Promise<Page<Solicitud>> {
        const res = await api.get<Page<Solicitud>>(`${BASE}/dashboard`, { params })
        return res.data
    },

    async misAsignadas(page = 0, size = 10): Promise<Page<Solicitud>> {
        const res = await api.get<Page<Solicitud>>(`${BASE}/mis-asignadas`, {
            params: { page, size },
        })
        return res.data
    },

    async tomar(id: number): Promise<Solicitud> {
        const res = await api.patch<Solicitud>(`${BASE}/${id}/tomar`)
        return res.data
    },


    async rechazar(id: number, motivo: string): Promise<Solicitud> {
        const res = await api.post<Solicitud>(`${BASE}/${id}/rechazar`, null, {
            params: { motivo },
        })
        return res.data
    },


    async emitir(id: number): Promise<Solicitud> {
        const res = await api.post<Solicitud>(`${BASE}/${id}/emitir`)
        return res.data
    },

    // ======================== TIPOS DE CERTIFICADO ========================

    async getTipos(): Promise<TipoCertificado[]> {
        const res = await api.get<TipoCertificado[]>('/tipos-certificado')
        return res.data
    },

    // ======================== DESCARGAS ========================
    async descargarArchivo(url: string, nombreArchivo: string): Promise<void> {
        const relativeUrl = url.replace(
            import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api',
            ''
        )
        const res = await api.get(relativeUrl, { responseType: 'blob' })
        const blobUrl = window.URL.createObjectURL(new Blob([res.data]))
        const link = document.createElement('a')
        link.href = blobUrl
        link.setAttribute('download', nombreArchivo)
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(blobUrl)
    },
}

export default solicitudService
