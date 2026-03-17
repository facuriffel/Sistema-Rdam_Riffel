import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import solicitudService from '@/services/solicitudService'
import toast from 'react-hot-toast'

const KEYS = {
    mis:       (page: number) => ['solicitudes', 'mis', page],
    dashboard: (params: object) => ['solicitudes', 'dashboard', params],
    detail:    (id: number) => ['solicitudes', id],
    tipos:     ['tipos-certificado'] as const,
}

/** Solicitudes del ciudadano logueado */
export function useMisSolicitudes(page = 0) {
    return useQuery({
        queryKey: KEYS.mis(page),
        queryFn:  () => solicitudService.misSolicitudes(page),
    })
}

/** Detalle de una solicitud */
export function useSolicitud(id: number) {
    return useQuery({
        queryKey: KEYS.detail(id),
        queryFn:  () => solicitudService.getById(id),
        enabled:  !!id,
    })
}

/** Dashboard interno con filtros */
export function useDashboard(params: object) {
    return useQuery({
        queryKey: KEYS.dashboard(params),
        queryFn:  () => solicitudService.dashboard(params as Parameters<typeof solicitudService.dashboard>[0]),
    })
}

/** Tipos de certificado activos */
export function useTiposCertificado() {
    return useQuery({
        queryKey: KEYS.tipos,
        queryFn:  solicitudService.getTipos,
        staleTime: Infinity,
    })
}

/** Mutación: aprobar solicitud (EN_REVISION → APROBADA) */
export function useAprobar() {
    const qc = useQueryClient()
    return useMutation({
        mutationFn: (id: number) => solicitudService.aprobar(id),
        onSuccess: (_, id) => {
            toast.success('Solicitud aprobada correctamente')
            qc.invalidateQueries({ queryKey: KEYS.detail(id) })
            qc.invalidateQueries({ queryKey: ['solicitudes', 'dashboard'] })
        },
        onError: () => toast.error('Error al aprobar la solicitud'),
    })
}

/** Mutación: rechazar solicitud (EN_REVISION → RECHAZADA) */
export function useRechazar() {
    const qc = useQueryClient()
    return useMutation({
        mutationFn: ({ id, motivo }: { id: number; motivo: string }) =>
            solicitudService.rechazar(id, motivo),
        onSuccess: (_, { id }) => {
            toast.success('Solicitud rechazada')
            qc.invalidateQueries({ queryKey: KEYS.detail(id) })
            qc.invalidateQueries({ queryKey: ['solicitudes', 'dashboard'] })
        },
        onError: () => toast.error('Error al rechazar la solicitud'),
    })
}

/** Mutación: habilitar pago (APROBADA → PENDIENTE_PAGO) */
export function useHabilitarPago() {
    const qc = useQueryClient()
    return useMutation({
        mutationFn: (id: number) => solicitudService.habilitarPago(id),
        onSuccess: (_, id) => {
            toast.success('Pago habilitado — el ciudadano ya puede pagar')
            qc.invalidateQueries({ queryKey: KEYS.detail(id) })
            qc.invalidateQueries({ queryKey: ['solicitudes', 'dashboard'] })
        },
        onError: () => toast.error('Error al habilitar el pago'),
    })
}

/** Mutación: emitir certificado (PAGADA → EMITIDA) */
export function useEmitir() {
    const qc = useQueryClient()
    return useMutation({
        mutationFn: (id: number) => solicitudService.emitir(id),
        onSuccess: (_, id) => {
            toast.success('Certificado emitido y enviado por email')
            qc.invalidateQueries({ queryKey: KEYS.detail(id) })
        },
        onError: () => toast.error('Error al emitir el certificado'),
    })
}

/** Mutación: tomar revisión (PENDIENTE_REVISION → EN_REVISION) */
export function useTomar() {
    const qc = useQueryClient()
    return useMutation({
        mutationFn: (id: number) => solicitudService.tomar(id),
        onSuccess: (_, id) => {
            toast.success('Solicitud tomada para revisión')
            qc.invalidateQueries({ queryKey: KEYS.detail(id) })
            qc.invalidateQueries({ queryKey: ['solicitudes', 'dashboard'] })
        },
        onError: () => toast.error('Error al tomar la solicitud'),
    })
}

/** Mutación: iniciar pago — redirige al usuario a PlusPagos via POST form */
export function useIniciarPago() {
    return useMutation({
        mutationFn: (id: number) => solicitudService.iniciarPago(id),
        onSuccess: (url) => {
            // El backend devuelve la URL con params. PlusPagos espera un POST.
            // Construimos un formulario oculto y lo enviamos.
            const [baseUrl, queryParams] = url.split('?')
            const params = new URLSearchParams(queryParams)

            const form = document.createElement('form')
            form.method = 'POST'
            form.action = baseUrl

            params.forEach((value, key) => {
                const field = document.createElement('input')
                field.type = 'hidden'
                field.name = key
                field.value = value
                form.appendChild(field)
            })

            document.body.appendChild(form)
            form.submit()
        },
        onError: () => toast.error('Error al generar el link de pago'),
    })
}
