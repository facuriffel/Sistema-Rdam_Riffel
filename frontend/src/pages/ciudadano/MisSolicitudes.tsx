import { Link, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { format } from 'date-fns'
import { es } from 'date-fns/locale'
import solicitudService from '@/services/solicitudService'
import Layout from '@/components/layout/Layout'
import LoadingSpinner from '@/components/common/LoadingSpinner'
import EstadoBadge from '@/components/common/EstadoBadge'

export default function MisSolicitudes() {
  const navigate = useNavigate()
  const { data, isLoading, error } = useQuery({
    queryKey: ['mis-solicitudes'],
    queryFn: () => solicitudService.misSolicitudes(),
  })

  return (
    <Layout>
      <div className="space-y-6">
        {/* Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Mis Solicitudes</h1>
            <p className="text-sm text-gray-500 mt-1">Seguimiento de tus solicitudes de certificados</p>
          </div>
          <Link to="/solicitudes/nueva" className="btn-primary">
            + Nueva Solicitud
          </Link>
        </div>

        {/* Content */}
        {isLoading && <LoadingSpinner />}

        {error && (
          <div className="card card-body text-center text-red-600">
            Error al cargar las solicitudes. Intentá de nuevo.
          </div>
        )}

        {!isLoading && !error && data?.content.length === 0 && (
          <div className="card card-body text-center py-16">
            <svg className="mx-auto h-12 w-12 text-gray-300 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
                d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
            </svg>
            <p className="text-gray-500 font-medium">No tenés solicitudes todavía</p>
            <p className="text-sm text-gray-400 mt-1">Creá tu primera solicitud de certificado</p>
            <Link to="/solicitudes/nueva" className="btn-primary mt-4 inline-block">
              Crear solicitud
            </Link>
          </div>
        )}

        {!isLoading && data && data.content.length > 0 && (
          <div className="space-y-3">
            {data.content.map((sol) => (
              <div
                key={sol.id}
                className="card card-body hover:shadow-md transition-shadow cursor-pointer"
                onClick={() => navigate(`/solicitudes/${sol.id}`)}
              >
                <div className="flex items-center justify-between">
                  <div className="flex flex-col gap-1">
                    <div className="flex items-center gap-3">
                      <span className="font-mono text-sm font-semibold text-gray-700">{sol.numeroSolicitud}</span>
                      <EstadoBadge estado={sol.estado} />
                    </div>
                    <p className="text-sm text-gray-600">{sol.tipoCertificado}</p>
                    <p className="text-xs text-gray-400">
                      Creada el {format(new Date(sol.fechaCreacion), "d 'de' MMMM yyyy", { locale: es })}
                    </p>
                  </div>
                  <div className="flex flex-col items-end gap-1">
                    <span className="text-base font-semibold text-gray-800">
                      ${sol.montoArancel.toLocaleString('es-AR')}
                    </span>
                    <svg className="w-4 h-4 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
                    </svg>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </Layout>
  )
}
