import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import usuarioService from '@/services/usuarioService'
import type { Usuario } from '@/types'
import Layout from '@/components/layout/Layout'
import LoadingSpinner from '@/components/common/LoadingSpinner'

export default function GestionUsuarios() {
  const qc = useQueryClient()
  const [showModal, setShowModal] = useState(false)
  const [formData, setFormData] = useState({ nombre: '', apellido: '', email: '', passwordTemporal: '' })

  const { data: usuarios, isLoading } = useQuery<Usuario[]>({
    queryKey: ['admin', 'usuarios'],
    queryFn: usuarioService.listar,
  })

  // Mutación para crear revisor
  const crearMutation = useMutation({
    mutationFn: () => usuarioService.crear(formData),
    onSuccess: () => {
      toast.success('Revisor creado correctamente')
      qc.invalidateQueries({ queryKey: ['admin', 'usuarios'] })
      setShowModal(false)
      setFormData({ nombre: '', apellido: '', email: '', passwordTemporal: '' })
    },
    onError: () => toast.error('Error al crear el revisor'),
  })

  // Mutación para activar/desactivar
  const toggleEstadoMutation = useMutation({
    mutationFn: ({ id, activo }: { id: number; activo: boolean }) =>
      activo ? usuarioService.desactivar(id) : usuarioService.activar(id),
    onSuccess: () => {
      toast.success('Estado actualizado')
      qc.invalidateQueries({ queryKey: ['admin', 'usuarios'] })
    },
    onError: () => toast.error('Error al actualizar el estado'),
  })

  return (
    <Layout>
      <div className="max-w-5xl mx-auto space-y-6">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Gestión de Usuarios</h1>
            <p className="text-sm text-gray-500 mt-1">Administración de equipo interno (Revisores)</p>
          </div>
          <button onClick={() => setShowModal(true)} className="btn-primary">
            + Nuevo Revisor
          </button>
        </div>

        {isLoading ? (
          <LoadingSpinner />
        ) : (
          <div className="table-container">
            <table className="table">
              <thead>
                <tr>
                  <th>Nombre</th>
                  <th>Email</th>
                  <th>Rol</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {usuarios?.map(u => (
                  <tr key={u.id}>
                    <td className="font-medium">{u.nombre} {u.apellido}</td>
                    <td>{u.email}</td>
                    <td>
                      <span className={`badge ${u.rol === 'ADMIN' ? 'badge-approved' : 'badge-review'}`}>
                        {u.rol}
                      </span>
                    </td>
                    <td>
                      <span className={`badge ${u.activo ? 'badge-emitted' : 'badge-cancelled'}`}>
                        {u.activo ? 'Activo' : 'Inactivo'}
                      </span>
                    </td>
                    <td>
                      <button
                        onClick={() => toggleEstadoMutation.mutate({ id: u.id, activo: u.activo })}
                        disabled={toggleEstadoMutation.isPending || u.rol === 'ADMIN'}
                        className={`text-sm font-medium ${
                          u.activo ? 'text-red-600 hover:text-red-800' : 'text-green-600 hover:text-green-800'
                        } disabled:opacity-50 disabled:cursor-not-allowed`}
                      >
                        {u.activo ? 'Desactivar' : 'Activar'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* Modal Crear Revisor */}
        {showModal && (
          <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 animate-fade-in">
            <div className="card w-full max-w-md mx-4 card-body shadow-xl space-y-4">
              <h3 className="text-lg font-bold">Crear Nuevo Revisor</h3>
              <p className="text-sm text-gray-500">
                Se enviará un email con una contraseña temporal para el primer acceso.
              </p>

              <div className="space-y-3">
                <div>
                  <label className="label">Nombre</label>
                  <input
                    type="text"
                    className="input"
                    value={formData.nombre}
                    onChange={e => setFormData({ ...formData, nombre: e.target.value })}
                  />
                </div>
                <div>
                  <label className="label">Apellido</label>
                  <input
                    type="text"
                    className="input"
                    value={formData.apellido}
                    onChange={e => setFormData({ ...formData, apellido: e.target.value })}
                  />
                </div>
                <div>
                  <label className="label">Email institucional</label>
                  <input
                    type="email"
                    className="input"
                    value={formData.email}
                    onChange={e => setFormData({ ...formData, email: e.target.value })}
                  />
                </div>
                <div>
                  <label className="label">Contraseña temporal</label>
                  <input
                    type="text"
                    className="input"
                    value={formData.passwordTemporal}
                    onChange={e => setFormData({ ...formData, passwordTemporal: e.target.value })}
                  />
                </div>
              </div>

              <div className="flex justify-end gap-3 mt-6">
                <button
                  onClick={() => setShowModal(false)}
                  className="btn-secondary"
                  disabled={crearMutation.isPending}
                >
                  Cancelar
                </button>
                <button
                  onClick={() => crearMutation.mutate()}
                  disabled={!formData.nombre || !formData.apellido || !formData.email || !formData.passwordTemporal || crearMutation.isPending}
                  className="btn-primary"
                >
                  {crearMutation.isPending ? 'Creando...' : 'Crear'}
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </Layout>
  )
}
