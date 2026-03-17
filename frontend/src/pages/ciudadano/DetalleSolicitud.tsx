import { useParams, useNavigate } from 'react-router-dom'
import {
  useSolicitud,
  useRechazar,
  useEmitir,
  useTomar,
  useIniciarPago,
} from '@/hooks/useSolicitudes'
import EstadoBadge from '@/components/common/EstadoBadge'
import Layout from '@/components/layout/Layout'
import { useAuth } from '@/hooks/useAuth'
import { format, intervalToDuration } from 'date-fns'
import { es } from 'date-fns/locale'
import { useState, useEffect } from 'react'
import { ArrowDownTrayIcon, CheckIcon, XMarkIcon, CreditCardIcon } from '@heroicons/react/24/outline'
import solicitudService from '@/services/solicitudService'

export default function DetalleSolicitud() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const { user } = useAuth()

  const { data: sol, isLoading } = useSolicitud(Number(id))
  const rechazar      = useRechazar()
  const emitir        = useEmitir()
  const tomar         = useTomar()
  const iniciarPago   = useIniciarPago()

  const [motivoRechazo, setMotivoRechazo]       = useState('')
  const [showRechazoModal, setShowRechazoModal] = useState(false)
  const [tiempoRestante, setTiempoRestante]     = useState<string>('')

  useEffect(() => {
    if (!sol?.fechaLimitePago || sol.estado !== 'PENDIENTE') return

    const calcular = () => {
      if (!sol?.fechaLimitePago) return
      const limite = new Date(sol.fechaLimitePago)
      const ahora = new Date()
      
      if (ahora >= limite) {
        setTiempoRestante('Expirado')
        return
      }

      const duration = intervalToDuration({ start: ahora, end: limite })
      const parts = []
      if (duration.days) parts.push(`${duration.days}d`)
      if (duration.hours || duration.days) parts.push(`${String(duration.hours).padStart(2, '0')}h`)
      parts.push(`${String(duration.minutes).padStart(2, '0')}m`)
      parts.push(`${String(duration.seconds).padStart(2, '0')}s`)
      
      setTiempoRestante(parts.join(' '))
    }

    calcular()
    const interval = setInterval(calcular, 1000)
    return () => clearInterval(interval)
  }, [sol?.fechaLimitePago, sol?.estado])

  const esInterno = user?.rol === 'REVISOR' || user?.rol === 'ADMIN'

  if (isLoading) return (
    <Layout>
      <div className="max-w-4xl mx-auto px-4 py-8 animate-pulse space-y-4">
        <div className="h-8 bg-gray-200 rounded w-1/3" />
        <div className="card card-body h-48 bg-gray-100" />
      </div>
    </Layout>
  )

  if (!sol) return (
    <Layout>
      <div className="max-w-4xl mx-auto px-4 py-8 text-center text-gray-500">
        Solicitud no encontrada.
      </div>
    </Layout>
  )

  const fmt = (d?: string) =>
    d ? format(new Date(d), "d 'de' MMMM yyyy, HH:mm", { locale: es }) : '—'

  return (
    <Layout>
      <div className="max-w-4xl mx-auto px-4 py-8">

        {/* Botón Volver */}
        <button
          onClick={() => navigate(-1)}
          className="mb-4 text-sm font-medium text-gray-500 hover:text-gray-900 flex items-center gap-1 transition-colors"
        >
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 19l-7-7m0 0l7-7m-7 7h18" />
          </svg>
          Volver
        </button>

        {/* Header */}
        <div className="flex items-start justify-between mb-6">
          <div>
            <h1 className="text-2xl font-bold">{sol.tipoCertificado}</h1>
            <p className="text-gray-500 text-sm">{sol.numeroSolicitud}</p>
          </div>
          <EstadoBadge estado={sol.estado} />
        </div>

        <div className="grid md:grid-cols-3 gap-6">

          {/* Columna principal (2/3) */}
          <div className="md:col-span-2 space-y-5">

            {/* Datos del ciudadano */}
            <div className="card card-body">
              <h2 className="text-base font-semibold mb-3">Datos del Ciudadano</h2>
              <dl className="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
                <dt className="text-gray-500">Nombre</dt>
                <dd className="font-medium">{sol.ciudadanoNombre}</dd>
                <dt className="text-gray-500">CUIL</dt>
                <dd className="font-medium">{sol.ciudadanoCuil ?? '—'}</dd>
                <dt className="text-gray-500">Email</dt>
                <dd className="font-medium">{sol.ciudadanoEmail}</dd>
                <dt className="text-gray-500">Monto</dt>
                <dd className="font-semibold text-primary-700">
                  ${sol.montoArancel.toLocaleString('es-AR')}
                </dd>
                {sol.revisorNombre && (
                  <>
                    <dt className="text-gray-500">Revisor</dt>
                    <dd className="font-medium">{sol.revisorNombre}</dd>
                  </>
                )}
              </dl>
            </div>

            {/* Documentos */}
            {sol.documentos.length > 0 && (
              <div className="card card-body">
                <h2 className="text-base font-semibold mb-3">Documentos Adjuntos</h2>
                <div className="space-y-2">
                  {sol.documentos.map((doc) => (
                    <button
                      key={doc.id}
                      onClick={() => solicitudService.descargarArchivo(doc.urlDescarga, doc.nombreOriginal)}
                      className="flex items-center justify-between px-3 py-2 bg-gray-50 rounded-lg hover:bg-primary-50 transition-colors text-sm w-full text-left"
                    >
                      <span className="text-gray-700 truncate">{doc.nombreOriginal}</span>
                      <ArrowDownTrayIcon className="w-4 h-4 text-primary-600 shrink-0 ml-2" />
                    </button>
                  ))}
                </div>
              </div>
            )}

            {/* Motivo de rechazo */}
            {sol.estado === 'RECHAZADA' && sol.motivoRechazo && (
              <div className="card card-body border-l-4 border-danger-500">
                <h2 className="text-base font-semibold text-danger-700 mb-2">Motivo de Rechazo</h2>
                <p className="text-sm text-gray-700">{sol.motivoRechazo}</p>
              </div>
            )}

            {/* Historial */}
            <div className="card card-body">
              <h2 className="text-base font-semibold mb-4">Historial de Estados</h2>
              <ol className="relative border-l-2 border-gray-200 ml-2 space-y-5">
                {sol.historial.map((h, i) => (
                  <li key={i} className="ml-5">
                    <div className="absolute -left-2 mt-1 w-4 h-4 rounded-full bg-primary-500 border-2 border-white" />
                    <p className="text-sm font-medium text-gray-800">
                      {h.estadoNuevo.replace(/_/g, ' ')}
                    </p>
                    <p className="text-xs text-gray-400">{fmt(h.fecha)} · {h.usuarioNombre}</p>
                    {h.observacion && (
                      <p className="text-xs text-gray-500 mt-0.5">{h.observacion}</p>
                    )}
                  </li>
                ))}
              </ol>
            </div>
          </div>

          {/* Columna acciones (1/3) */}
          <div className="space-y-4">
            <div className="card card-body">
              <h2 className="text-base font-semibold mb-3">Fechas</h2>
              <dl className="text-sm space-y-2">
                <dt className="text-gray-500">Creación</dt>
                <dd>{fmt(sol.fechaCreacion)}</dd>
                {sol.fechaLimitePago && (
                  <>
                    <dt className="text-gray-500">Límite de pago</dt>
                    <dd className="font-medium text-warning-600">{fmt(sol.fechaLimitePago)}</dd>
                  </>
                )}
                {sol.fechaEmision && (
                  <>
                    <dt className="text-gray-500">Emisión</dt>
                    <dd>{fmt(sol.fechaEmision)}</dd>
                  </>
                )}
              </dl>
            </div>

            {/* Botones condicionales */}
            <div className="card card-body space-y-3">

              {/* ── CIUDADANO: pagar ── */}
              {sol.estado === 'PENDIENTE' && user?.rol === 'CIUDADANO' && (
                <button
                  onClick={() => iniciarPago.mutate(sol.id)}
                  disabled={iniciarPago.isPending}
                  className="btn-primary w-full flex items-center justify-center gap-2"
                >
                  <CreditCardIcon className="w-4 h-4" />
                  {iniciarPago.isPending ? 'Redirigiendo...' : 'Pagar Ahora'}
                </button>
              )}

              {/* ── CIUDADANO: descargar certificado ── */}
              {sol.estado === 'PUBLICADA' && sol.urlDescargaCertificado && (
                <button
                  onClick={() =>
                    solicitudService.descargarArchivo(
                      sol.urlDescargaCertificado!,
                      `Certificado_${sol.numeroSolicitud}.pdf`
                    )
                  }
                  className="btn-secondary w-full flex items-center justify-center gap-2"
                >
                  <ArrowDownTrayIcon className="w-4 h-4" />
                  Descargar PDF
                </button>
              )}

              {/* ── INTERNO: tomar revisión ── */}
              {esInterno && sol.estado === 'PAGADA' && !sol.revisorNombre && (
                <button
                  onClick={() => tomar.mutate(sol.id)}
                  disabled={tomar.isPending}
                  className="btn-primary w-full"
                >
                  {tomar.isPending ? 'Tomar Revisión' : 'Tomar Revisión'}
                </button>
              )}

              {/* ── INTERNO: emitir certificado (PAGADA + Revisor asignado) ── */}
              {esInterno && sol.estado === 'PAGADA' && sol.revisorNombre && (
                <div className="space-y-3">
                  <button
                    onClick={() => emitir.mutate(sol.id)}
                    disabled={emitir.isPending}
                    className="btn-primary w-full flex items-center justify-center gap-2"
                   >
                    <CheckIcon className="w-4 h-4" />
                    {emitir.isPending ? 'Emitiendo...' : 'Revisar y Emitir'}
                  </button>
                  <button
                    onClick={() => setShowRechazoModal(true)}
                    className="btn-danger w-full flex items-center justify-center gap-2"
                  >
                    <XMarkIcon className="w-4 h-4" />
                    Rechazar
                  </button>
                </div>
              )}


              {/* Mensaje informativo para el ciudadano según estado */}
              {user?.rol === 'CIUDADANO' && sol.estado === 'PAGADA' && (
                <div className="rounded-lg bg-yellow-50 p-3 text-xs text-yellow-700">
                  Tu pago fue confirmado. Tu solicitud está siendo procesada y revisada por el equipo.
                </div>
              )}

              {user?.rol === 'CIUDADANO' && sol.estado === 'PENDIENTE' && (
                <div className="rounded-lg bg-blue-50 p-4 border border-blue-100 shadow-sm">
                  <p className="text-xs text-blue-700 leading-relaxed mb-3">
                    Recordá completar el pago para que podamos procesar tu certificado.
                  </p>
                  {sol.fechaLimitePago && (
                    <div className="flex items-center gap-2 px-3 py-2 bg-white rounded-md border border-blue-200">
                      <span className="text-lg">⏳</span>
                      <div>
                        <p className="text-[10px] uppercase tracking-wider text-blue-500 font-bold">Tiempo restante</p>
                        <p className="text-sm font-mono font-bold text-blue-800">
                          {tiempoRestante}
                        </p>
                      </div>
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Modal de rechazo */}
        {showRechazoModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 animate-fade-in">
            <div className="card w-full max-w-md mx-4 card-body shadow-xl">
              <h3 className="font-semibold text-lg mb-3">Motivo de Rechazo</h3>
              <textarea
                rows={4}
                className="input resize-none"
                placeholder="Describí el motivo del rechazo (mínimo 10 caracteres)..."
                value={motivoRechazo}
                onChange={(e) => setMotivoRechazo(e.target.value)}
              />
              <div className="flex gap-3 mt-4 justify-end">
                <button onClick={() => setShowRechazoModal(false)} className="btn-secondary">
                  Cancelar
                </button>
                <button
                  disabled={motivoRechazo.trim().length < 10 || rechazar.isPending}
                  onClick={() => {
                    rechazar.mutate({ id: sol.id, motivo: motivoRechazo })
                    setShowRechazoModal(false)
                  }}
                  className="btn-danger"
                >
                  {rechazar.isPending ? 'Rechazando...' : 'Confirmar Rechazo'}
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </Layout>
  )
}
