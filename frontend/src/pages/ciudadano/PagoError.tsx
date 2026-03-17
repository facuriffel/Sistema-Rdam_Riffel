import { useParams, useNavigate } from 'react-router-dom'
import Layout from '@/components/layout/Layout'

/**
 * PlusPagos redirige aquí cuando un pago falla o es rechazado:
 *   GET /solicitud/:id/pago-error
 */
export default function PagoError() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()

  return (
    <Layout>
      <div className="max-w-lg mx-auto px-4 py-16 text-center">
        {/* Ícono de error */}
        <div className="mx-auto mb-6 flex h-20 w-20 items-center justify-center rounded-full bg-red-100">
          <svg className="h-10 w-10 text-red-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        </div>

        <h1 className="text-2xl font-bold text-gray-900 mb-2">El pago no pudo procesarse</h1>
        <p className="text-gray-500 mb-1">
          Tu pago fue rechazado o cancelado.
        </p>
        <p className="text-gray-400 text-sm mb-8">
          Podés intentarlo nuevamente desde el detalle de tu solicitud. El plazo de pago sigue vigente.
        </p>

        <div className="flex gap-3 justify-center">
          <button
            onClick={() => navigate('/mis-solicitudes')}
            className="btn-secondary"
          >
            Ver mis solicitudes
          </button>
          <button
            onClick={() => navigate(`/solicitudes/${id}`, { replace: true })}
            className="btn-primary"
          >
            Intentar de nuevo
          </button>
        </div>
      </div>
    </Layout>
  )
}
