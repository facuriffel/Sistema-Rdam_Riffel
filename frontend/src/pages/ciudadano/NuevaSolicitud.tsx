import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useDropzone } from 'react-dropzone'
import toast from 'react-hot-toast'
import solicitudService from '@/services/solicitudService'
import Layout from '@/components/layout/Layout'
import LoadingSpinner from '@/components/common/LoadingSpinner'
import type { TipoCertificado } from '@/types'

export default function NuevaSolicitud() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [selectedTipo, setSelectedTipo] = useState<TipoCertificado | null>(null)
  const [archivos, setArchivos] = useState<File[]>([])

  const { data: tipos, isLoading } = useQuery({
    queryKey: ['tipos-certificado'],
    queryFn: solicitudService.getTipos,
  })

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    accept: { 'application/pdf': ['.pdf'], 'image/jpeg': ['.jpg', '.jpeg'], 'image/png': ['.png'] },
    maxSize: 10 * 1024 * 1024,
    onDrop: (accepted, rejected) => {
      if (rejected.length > 0) toast.error('Archivo rechazado: máximo 10MB, solo PDF/JPG/PNG')
      setArchivos((prev) => [...prev, ...accepted])
    },
  })

  const crearMutation = useMutation({
    mutationFn: async () => {
      const targetTipo = selectedTipo || (tipos && tipos.length > 0 ? tipos[0] : null)
      if (!targetTipo) throw new Error('No hay tipos de certificado disponibles')
      const sol = await solicitudService.crear(targetTipo.id)
      if (archivos.length > 0) {
        await solicitudService.subirDocumentos(sol.id, archivos)
      }
      return sol
    },
    onSuccess: (sol) => {
      toast.success('Solicitud creada correctamente')
      queryClient.invalidateQueries({ queryKey: ['mis-solicitudes'] })
      navigate(`/solicitudes/${sol.id}`)
    },
    onError: () => {
      toast.error('Error al crear la solicitud. Verificá los datos.')
    },
  })

  const removeArchivo = (index: number) =>
    setArchivos((prev) => prev.filter((_, i) => i !== index))

  return (
    <Layout>
      <div className="max-w-2xl mx-auto space-y-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Nueva Solicitud</h1>
          <p className="text-sm text-gray-500 mt-1">Seleccioná el tipo de certificado que necesitás</p>
        </div>

        {isLoading && <LoadingSpinner />}

        {!isLoading && tipos && (
          <div className="card card-body space-y-6">

            {/* Selección de tipo automatizada */}
            <div>
              <label className="label">Trámite a solicitar</label>
              <div className="mt-2">
                <div className="text-left p-6 rounded-xl border-2 border-primary-500 bg-primary-50">
                  <div className="flex justify-between items-start">
                    <div>
                      <p className="font-medium text-lg text-gray-900">
                        {tipos[0]?.nombre || 'Certificado de Libre Deuda Alimentaria (RDAM)'}
                      </p>
                      <p className="text-sm text-gray-600 mt-1">
                        {tipos[0]?.descripcion || 'Certifica el estado actual de deuda del ciudadano.'}
                      </p>
                      
                      <div className="mt-4 p-3 bg-white rounded-lg border border-primary-100">
                        <p className="text-xs font-semibold text-gray-700 mb-2">Requisitos para este trámite:</p>
                        <ul className="space-y-1">
                          {tipos[0]?.documentosRequeridos?.map((doc, i) => (
                            <li key={i} className="text-sm text-gray-600 flex items-center gap-2">
                              <span className="w-1.5 h-1.5 rounded-full bg-primary-400 inline-block" />
                              {doc}
                            </li>
                          )) || (
                            <li className="text-sm text-gray-600 flex items-center gap-2">
                              <span className="w-1.5 h-1.5 rounded-full bg-primary-400 inline-block" />
                              DNI (Frente y Dorso)
                            </li>
                          )}
                        </ul>
                      </div>
                    </div>
                    <span className="text-xl font-bold text-primary-700 ml-4 whitespace-nowrap bg-white px-3 py-1 rounded-lg border border-primary-100 shadow-sm">
                      ${tipos[0]?.montoArancel?.toLocaleString('es-AR') || '500'}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            {/* Upload de documentos */}
            <div>
              <label className="label">Documentos adjuntos (PDF, JPG, PNG — máx. 10MB c/u)</label>
              <div
                {...getRootProps()}
                className={`mt-2 border-2 border-dashed rounded-xl p-8 text-center cursor-pointer transition-colors ${
                  isDragActive ? 'border-primary-400 bg-primary-50' : 'border-gray-300 hover:border-gray-400'
                }`}
              >
                <input {...getInputProps()} />
                <svg className="mx-auto h-8 w-8 text-gray-400 mb-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
                    d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                </svg>
                <p className="text-sm text-gray-500">
                  {isDragActive ? 'Soltá los archivos aquí' : 'Arrastrá archivos o hacé click para seleccionar'}
                </p>
              </div>

              {archivos.length > 0 && (
                <ul className="mt-3 space-y-2">
                  {archivos.map((f, i) => (
                    <li key={i} className="flex items-center justify-between text-sm bg-gray-50 rounded-lg px-3 py-2">
                      <span className="text-gray-700 truncate">{f.name}</span>
                      <button
                        type="button"
                        onClick={() => removeArchivo(i)}
                        className="text-red-400 hover:text-red-600 ml-2 shrink-0"
                      >
                        ✕
                      </button>
                    </li>
                  ))}
                </ul>
              )}
            </div>

            {/* Botones */}
            <div className="flex items-center gap-3 pt-2">
              <button
                type="button"
                onClick={() => navigate(-1)}
                className="btn-secondary flex-1"
              >
                Cancelar
              </button>
              <button
                type="button"
                disabled={!tipos || tipos.length === 0 || crearMutation.isPending}
                onClick={() => crearMutation.mutate()}
                className="btn-primary flex-1"
              >
                {crearMutation.isPending ? 'Creando...' : 'Crear solicitud'}
              </button>
            </div>
          </div>
        )}
      </div>
    </Layout>
  )
}
