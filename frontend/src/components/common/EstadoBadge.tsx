import type { EstadoSolicitud } from '@/types'

const CONFIG: Record<EstadoSolicitud, { label: string; className: string }> = {
  PENDIENTE: { label: 'Pendiente Pago', className: 'badge-pending' },
  PAGADA:    { label: 'Pago Confirmado', className: 'badge-paid'    },
  PUBLICADA: { label: 'Publicada',       className: 'badge-emitted' },
  RECHAZADA: { label: 'Rechazada',       className: 'badge-rejected' },
  CANCELADA: { label: 'Cancelada',       className: 'badge-cancelled'},
}

interface Props {
  estado: EstadoSolicitud
}

export default function EstadoBadge({ estado }: Props) {
  const { label, className } = CONFIG[estado] ?? { label: estado, className: 'badge-pending' }
  return <span className={className}>{label}</span>
}
