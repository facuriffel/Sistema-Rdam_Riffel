import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '@/hooks/useAuth'
import toast from 'react-hot-toast'

const schema = z.object({
  nombre:   z.string().min(2, 'Mínimo 2 caracteres').max(100),
  apellido: z.string().min(2, 'Mínimo 2 caracteres').max(100),
  email:    z.string().email('Email inválido'),
  cuil:     z.string().regex(/^\d{11}$/, 'El CUIL debe tener exactamente 11 dígitos'),
})
type Form = z.infer<typeof schema>

export default function Registro() {
  const { register: registerUser } = useAuth()
  const navigate = useNavigate()

  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<Form>({
    resolver: zodResolver(schema),
  })

  const onSubmit = async (data: Form) => {
    try {
      await registerUser(data)
      toast.success('¡Registro exitoso! Ya podés iniciar sesión.')
      navigate('/login', { replace: true })
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { error?: { message?: string } } } })
        ?.response?.data?.error?.message ?? 'Error al registrar. Intentá de nuevo.'
      toast.error(msg)
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-900 via-indigo-800 to-blue-900 flex items-center justify-center px-4 py-12 relative overflow-hidden">
      
      {/* Background Decorativo Abstracto */}
      <div className="absolute inset-0 pointer-events-none -z-10">
        <div className="absolute top-[-10%] left-[-10%] w-[50vw] h-[50vw] rounded-full bg-blue-500/20 blur-[120px] mix-blend-screen" />
        <div className="absolute bottom-[-10%] right-[-10%] w-[50vw] h-[50vw] rounded-full bg-purple-500/20 blur-[120px] mix-blend-screen" />
      </div>

      <div className="w-full max-w-lg animate-fade-in relative z-10">

        {/* Header */}
        <div className="text-center mb-10">
          <div className="inline-flex items-center justify-center w-20 h-20 bg-white/10 backdrop-blur-xl border border-white/20 rounded-3xl mb-6 shadow-2xl">
            <svg className="w-10 h-10 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
                d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" />
            </svg>
          </div>
          <h1 className="text-4xl font-extrabold text-white tracking-tight">Registro</h1>
          <p className="text-indigo-200 mt-2 font-medium">Creá tu cuenta ciudadana de RDAM</p>
        </div>

        {/* Card Contenedor */}
        <div className="bg-white/95 backdrop-blur-md rounded-[2rem] p-8 shadow-[0_20px_60px_-15px_rgba(0,0,0,0.5)] border border-white/20">
          <h2 className="text-2xl font-bold text-gray-800 mb-2">Datos Personales</h2>
          <p className="text-gray-500 mb-6 text-sm">Completá este formulario. No te pediremos contraseña.</p>

          <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-5">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="text-sm font-semibold text-gray-700 block mb-1.5" htmlFor="nombre">Nombre</label>
                <input id="nombre" className={`block w-full px-4 py-3 rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 focus:bg-white transition-all shadow-sm ${errors.nombre ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                  placeholder="Juan" {...register('nombre')} />
                {errors.nombre && <p className="text-sm text-red-500 mt-1 font-medium">{errors.nombre.message}</p>}
              </div>
              <div>
                <label className="text-sm font-semibold text-gray-700 block mb-1.5" htmlFor="apellido">Apellido</label>
                <input id="apellido" className={`block w-full px-4 py-3 rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 focus:bg-white transition-all shadow-sm ${errors.apellido ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                  placeholder="Pérez" {...register('apellido')} />
                {errors.apellido && <p className="text-sm text-red-500 mt-1 font-medium">{errors.apellido.message}</p>}
              </div>
            </div>

            <div>
              <label className="text-sm font-semibold text-gray-700 block mb-1.5" htmlFor="cuil">CUIL (11 dígitos, sin guiones)</label>
              <input id="cuil" type="text" inputMode="numeric" maxLength={11}
                className={`block w-full px-4 py-3 rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 focus:bg-white transition-all shadow-sm ${errors.cuil ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                placeholder="20123456789"
                {...register('cuil')} />
              {errors.cuil && <p className="text-sm text-red-500 mt-1 font-medium">{errors.cuil.message}</p>}
            </div>

            <div>
              <label className="text-sm font-semibold text-gray-700 block mb-1.5" htmlFor="email">Email</label>
              <input id="email" type="email" 
                className={`block w-full px-4 py-3 rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 focus:bg-white transition-all shadow-sm ${errors.email ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                placeholder="tu@email.com" {...register('email')} />
              {errors.email && <p className="text-sm text-red-500 mt-1 font-medium">{errors.email.message}</p>}
            </div>

            <button type="submit" disabled={isSubmitting} 
                    className="w-full bg-primary-600 hover:bg-primary-700 text-white font-semibold py-3.5 px-4 rounded-xl shadow-lg shadow-primary-500/30 transition-all hover:-translate-y-0.5 mt-2">
              {isSubmitting ? 'Registrando...' : 'Crear Cuenta'}
            </button>
          </form>

          <div className="mt-6 text-center border-t border-gray-100 pt-6">
            <p className="text-sm text-gray-500">
              ¿Ya tenés cuenta?{' '}
              <Link to="/login" className="text-primary-600 font-semibold hover:text-primary-800 transition-colors">
                Iniciá sesión acá
              </Link>
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}
