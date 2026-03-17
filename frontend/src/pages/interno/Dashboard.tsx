import { useState } from 'react'
import { useDashboard } from '@/hooks/useSolicitudes'
import EstadoBadge from '@/components/common/EstadoBadge'
import { MagnifyingGlassIcon, FunnelIcon } from '@heroicons/react/24/outline'
import { format } from 'date-fns'
import { es } from 'date-fns/locale'
import { useNavigate } from 'react-router-dom'
import Layout from '@/components/layout/Layout'

const ESTADOS = ['PENDIENTE', 'PAGADA', 'PUBLICADA', 'RECHAZADA', 'CANCELADA']

export default function Dashboard() {
  const navigate = useNavigate()
  const [busqueda, setBusqueda] = useState('')
  const [estado,   setEstado]   = useState('')
  const [page,     setPage]     = useState(0)

  const params = {
    ...(busqueda && { numero: busqueda }),
    ...(estado   && { estado }),
    page,
    size: 20,
  }

  const { data, isLoading } = useDashboard(params)

  const fmt = (d: string) => format(new Date(d), "d MMM yyyy", { locale: es })

  return (
    <Layout>
      <div className="max-w-7xl mx-auto">
        <h1 className="text-2xl font-bold mb-6">Dashboard Interno</h1>

      {/* Métricas rápidas */}
      <div className="grid grid-cols-3 gap-4 mb-6">
        {[
          { label: 'Nuevas (Pagadas)', value: data?.content.filter(s => s.estado === 'PAGADA').length ?? '—' },
          { label: 'Publicadas Hoy', value: data?.content.filter(s => s.estado === 'PUBLICADA').length ?? '—' },
          { label: 'Pendientes Pago', value: data?.content.filter(s => s.estado === 'PENDIENTE').length ?? '—' },
        ].map(m => (
          <div key={m.label} className="card card-body text-center">
            <p className="text-3xl font-bold text-primary-700">{m.value}</p>
            <p className="text-sm text-gray-500 mt-1">{m.label}</p>
          </div>
        ))}
      </div>

      {/* Filtros */}
      <div className="flex gap-3 mb-4">
        <div className="relative flex-1">
          <MagnifyingGlassIcon className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <input
            type="text"
            className="input pl-9"
            placeholder="Buscar por nro. solicitud o CUIL..."
            value={busqueda}
            onChange={e => { setBusqueda(e.target.value); setPage(0) }}
          />
        </div>
        <div className="relative">
          <FunnelIcon className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <select
            className="input pl-9 pr-8"
            value={estado}
            onChange={e => { setEstado(e.target.value); setPage(0) }}
          >
            <option value="">Todos los estados</option>
            {ESTADOS.map(e => (
              <option key={e} value={e}>{e.replace(/_/g, ' ')}</option>
            ))}
          </select>
        </div>
      </div>

      {/* Tabla */}
      <div className="table-container">
        <table className="table">
          <thead>
            <tr>
              <th>#</th>
              <th>Ciudadano</th>
              <th>Tipo</th>
              <th>Estado</th>
              <th>Fecha</th>
              <th>Monto</th>
            </tr>
          </thead>
          <tbody>
            {isLoading && (
              <tr><td colSpan={6} className="text-center py-8 text-gray-400">Cargando...</td></tr>
            )}
            {!isLoading && data?.content.length === 0 && (
              <tr><td colSpan={6} className="text-center py-8 text-gray-400">Sin resultados</td></tr>
            )}
            {data?.content.map(s => (
              <tr
                key={s.id}
                className="cursor-pointer"
                onClick={() => navigate(`/solicitudes/${s.id}`)}
              >
                <td className="font-mono text-xs text-gray-500">{s.numeroSolicitud}</td>
                <td>
                  <p className="font-medium">{s.ciudadanoNombre}</p>
                  <p className="text-xs text-gray-400">{s.ciudadanoCuil}</p>
                </td>
                <td>{s.tipoCertificado}</td>
                <td><EstadoBadge estado={s.estado} /></td>
                <td className="text-gray-500 text-sm">{fmt(s.fechaCreacion)}</td>
                <td className="font-semibold">${s.montoArancel.toLocaleString('es-AR')}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Paginación */}
      {data && data.totalPages > 1 && (
        <div className="flex justify-center gap-2 mt-4">
          <button onClick={() => setPage(p => p - 1)} disabled={data.first} className="btn-secondary">
            Anterior
          </button>
          <span className="self-center text-sm text-gray-600">
            {data.number + 1} / {data.totalPages}
          </span>
          <button onClick={() => setPage(p => p + 1)} disabled={data.last} className="btn-secondary">
            Siguiente
          </button>
        </div>
      )}
      </div>
    </Layout>
  )
}
