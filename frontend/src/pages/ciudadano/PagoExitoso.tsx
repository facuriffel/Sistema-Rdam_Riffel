import { useParams, useNavigate } from 'react-router-dom'
import { useEffect } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import Layout from '@/components/layout/Layout'

/**
 * PlusPagos redirige aquí después de un pago exitoso:
 *   GET /solicitud/:id/pago-exitoso
 *
 * Invalida el caché de la solicitud para que se refresque con el estado PAGADA
 * (el webhook ya habrá procesado el pago para entonces).
 */
export default function PagoExitoso() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const qc = useQueryClient()

  useEffect(() => {
    // Invalidar caché para obtener el estado actualizado desde el servidor
    if (id) {
      qc.invalidateQueries({ queryKey: ['solicitudes', Number(id)] })
    }
    // Redirigir al detalle después de 3 segundos
    const timer = setTimeout(() => {
      navigate(`/solicitudes/${id}`, { replace: true })
    }, 3000)
    return () => clearTimeout(timer)
  }, [id, navigate, qc])

  return (
    <Layout>
      <div className="max-w-lg mx-auto px-4 py-16 text-center">
        {/* Ícono de éxito */}
        <div className="mx-auto mb-6 flex h-20 w-20 items-center justify-center rounded-full bg-green-100">
          <svg className="h-10 w-10 text-green-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
          </svg>
        </div>

        <h1 className="text-2xl font-bold text-gray-900 mb-2">¡Pago confirmado!</h1>
        <p className="text-gray-500 mb-1">
          Tu pago fue procesado correctamente.
        </p>
        <p className="text-gray-400 text-sm mb-8">
          El equipo emitirá tu certificado en breve. Recibirás una notificación por email.
        </p>

        <p className="text-xs text-gray-400 mb-6">Redirigiendo a tu solicitud en unos segundos...</p>

        <button
          onClick={() => navigate(`/solicitudes/${id}`, { replace: true })}
          className="btn-primary"
        >
          Ver mi solicitud ahora
        </button>
      </div>
    </Layout>
  )
}
