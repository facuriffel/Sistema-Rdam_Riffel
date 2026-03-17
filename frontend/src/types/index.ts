// ============================================================
// Tipos globales RDAM
// ============================================================

// ======================== ENUMS ========================

export type Rol = 'CIUDADANO' | 'REVISOR' | 'ADMIN'

export type EstadoSolicitud =
    | 'PENDIENTE'
    | 'PAGADA'
    | 'PUBLICADA'
    | 'RECHAZADA'
    | 'CANCELADA'

// ======================== USUARIO ========================

export interface Usuario {
    id: number
    email: string
    nombre: string
    apellido: string
    cuil?: string
    rol: Rol
    activo: boolean
    debeCambiarPassword: boolean
    ultimoLogin?: string
}

// ======================== AUTH ========================

export interface LoginRequest {
    email: string
    password: string
}

export interface SolicitudOtpRequest {
    email: string
}

export interface ValidarOtpRequest {
    email: string
    otp: string
}

export interface LoginResponse {
    token: string
    tipo: string
    email: string
    nombre: string
    apellido: string
    rol: Rol
    debeCambiarPassword: boolean
}

export interface RegistroRequest {
    nombre: string
    apellido: string
    email: string
    cuil: string
}

// ======================== TIPO CERTIFICADO ========================

export interface TipoCertificado {
    id: number
    nombre: string
    descripcion: string
    montoArancel: number
    documentosRequeridos: string[]
    activo: boolean
}

// ======================== SOLICITUD ========================

export interface DocumentoAdjunto {
    id: number
    nombreOriginal: string
    mimeType: string
    tamanioBytes: number
    urlDescarga: string
}

export interface HistorialEstado {
    estadoAnterior: string | null
    estadoNuevo: string
    usuarioNombre: string
    observacion?: string
    fecha: string
}

export interface Solicitud {
    id: number
    numeroSolicitud: string
    estado: EstadoSolicitud
    tipoCertificado: string
    montoArancel: number
    ciudadanoNombre: string
    ciudadanoCuil: string
    ciudadanoEmail: string
    revisorNombre?: string
    fechaCreacion: string
    fechaLimitePago?: string
    fechaEmision?: string
    documentos: DocumentoAdjunto[]
    historial: HistorialEstado[]
    motivoRechazo?: string
    urlDescargaCertificado?: string
}

// ======================== PAGINACIÓN ========================

export interface Page<T> {
    content: T[]
    totalElements: number
    totalPages: number
    number: number      // página actual (0-indexed)
    size: number
    first: boolean
    last: boolean
}

// ======================== ERROR API ========================

export interface ApiError {
    error: {
        code: string
        message: string
        details?: Record<string, string>
        timestamp: string
    }
}
