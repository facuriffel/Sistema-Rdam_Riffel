import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useNavigate } from 'react-router-dom'
import { useMutation } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import usuarioService from '@/services/usuarioService'
import { useAuth } from '@/hooks/useAuth'

const schema = z.object({
  passwordActual: z.string().min(1, 'Requerido'),
  passwordNuevo:  z.string().min(8, 'Mínimo 8 caracteres'),
  confirmacion:   z.string(),
}).refine((d) => d.passwordNuevo === d.confirmacion, {
  message: 'Las contraseñas no coinciden',
  path: ['confirmacion'],
}).refine((d) => d.passwordActual !== d.passwordNuevo, {
  message: 'La nueva contraseña debe ser diferente a la actual',
  path: ['passwordNuevo'],
})

type Form = z.infer<typeof schema>

/**
 * Página de cambio de contraseña obligatorio.
 * Se muestra cuando `user.debeCambiarPassword === true`
 * (revisores creados por el admin con contraseña temporal).
 */
export default function CambiarPassword() {
  const navigate = useNavigate()
  const { user, logout } = useAuth()

  const { register, handleSubmit, formState: { errors } } = useForm<Form>({
    resolver: zodResolver(schema),
  })

  const mutation = useMutation({
    mutationFn: (data: Form) =>
      usuarioService.cambiarPassword({
        passwordActual: data.passwordActual,
        passwordNuevo: data.passwordNuevo,
      }),
    onSuccess: () => {
      toast.success('Contraseña actualizada. Por favor ingresá de nuevo.')
      logout()
      navigate('/login', { replace: true })
    },
    onError: () => {
      toast.error('La contraseña actual es incorrecta.')
    },
  })

  return (
    <div className="min-h-screen bg-gradient-to-br from-primary-900 via-primary-800 to-primary-700 flex items-center justify-center px-4">
      <div className="w-full max-w-md animate-fade-in">

        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-16 h-16 bg-white rounded-2xl mb-4 shadow-lg">
            <svg className="w-9 h-9 text-primary-700" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                d="M15 7a2 2 0 012 2m4 0a6 6 0 01-7.743 5.743L11 17H9v2H7v2H4a1 1 0 01-1-1v-2.586a1 1 0 01.293-.707l5.964-5.964A6 6 0 1121 9z" />
            </svg>
          </div>
          <h1 className="text-2xl font-bold text-white">Cambiar contraseña</h1>
          <p className="text-primary-200 mt-2 text-sm max-w-xs mx-auto">
            Hola <strong>{user?.nombre}</strong>, tu cuenta tiene una contraseña temporal.
            Debés cambiarla antes de continuar.
          </p>
        </div>

        <div className="card card-body shadow-2xl">
          <form onSubmit={handleSubmit((d) => mutation.mutate(d))} noValidate className="space-y-4">

            <div>
              <label className="label" htmlFor="passwordActual">Contraseña actual (temporal)</label>
              <input
                id="passwordActual" type="password"
                className={errors.passwordActual ? 'input-error' : 'input'}
                placeholder="Contraseña que te enviaron"
                {...register('passwordActual')}
              />
              {errors.passwordActual && <p className="field-error">{errors.passwordActual.message}</p>}
            </div>

            <div>
              <label className="label" htmlFor="passwordNuevo">Nueva contraseña</label>
              <input
                id="passwordNuevo" type="password"
                className={errors.passwordNuevo ? 'input-error' : 'input'}
                placeholder="Mínimo 8 caracteres"
                {...register('passwordNuevo')}
              />
              {errors.passwordNuevo && <p className="field-error">{errors.passwordNuevo.message}</p>}
            </div>

            <div>
              <label className="label" htmlFor="confirmacion">Confirmar nueva contraseña</label>
              <input
                id="confirmacion" type="password"
                className={errors.confirmacion ? 'input-error' : 'input'}
                placeholder="Repetí la contraseña"
                {...register('confirmacion')}
              />
              {errors.confirmacion && <p className="field-error">{errors.confirmacion.message}</p>}
            </div>

            <button
              type="submit"
              disabled={mutation.isPending}
              className="btn-primary w-full mt-2"
            >
              {mutation.isPending ? 'Guardando...' : 'Guardar nueva contraseña'}
            </button>
          </form>
        </div>
      </div>
    </div>
  )
}
