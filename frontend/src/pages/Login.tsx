import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '@/hooks/useAuth'
import toast from 'react-hot-toast'

// ======================= ESQUEMAS =======================

const ciudadanoStep1Schema = z.object({
  email: z.string().email('Email inválido'),
})
type CiudadanoStep1Form = z.infer<typeof ciudadanoStep1Schema>

const ciudadanoStep2Schema = z.object({
  otp: z.string().length(6, 'Debe tener exactamente 6 dígitos'),
})
type CiudadanoStep2Form = z.infer<typeof ciudadanoStep2Schema>

const staffSchema = z.object({
  email: z.string().email('Email inválido'),
  password: z.string().min(1, 'La contraseña es obligatoria'),
})
type StaffForm = z.infer<typeof staffSchema>

// ========================================================

type FlowType = 'ciudadano_step1' | 'ciudadano_step2' | 'staff'

export default function Login() {
  const { login, solicitarOtp, validarOtp } = useAuth()
  const navigate = useNavigate()

  const [flow, setFlow] = useState<FlowType>('ciudadano_step1')
  const [citizenEmail, setCitizenEmail] = useState('')
  const [isProcessing, setIsProcessing] = useState(false)

  // -- Forms --
  const formCiudadano1 = useForm<CiudadanoStep1Form>({ resolver: zodResolver(ciudadanoStep1Schema) })
  const formCiudadano2 = useForm<CiudadanoStep2Form>({ resolver: zodResolver(ciudadanoStep2Schema) })
  const formStaff = useForm<StaffForm>({ resolver: zodResolver(staffSchema) })

  // -- Handlers --
  const onSolicitarOtp = async (data: CiudadanoStep1Form) => {
    setIsProcessing(true)
    try {
      await solicitarOtp(data.email)
      setCitizenEmail(data.email)
      setFlow('ciudadano_step2')
      toast.success('Código enviado a tu correo')
    } catch {
      // Como seguridad, si el correo no existe o algo falla, no bloqueamos la UI ni damos demasiada información.
      // Pero para UX mostramos un mensaje genérico.
      toast.error('Si el correo está registrado, enviamos un código.')
      // Aún así avanzamos o podemos quedarnos, dependemos de si la API lanza 500 o 200 siempre.
      // Nuestra API retorna 200 silencioso.
      setCitizenEmail(data.email)
      setFlow('ciudadano_step2')
    } finally {
      setIsProcessing(false)
    }
  }

  const onValidarOtp = async (data: CiudadanoStep2Form) => {
    setIsProcessing(true)
    try {
      const res = await validarOtp(citizenEmail, data.otp)
      toast.success(`Bienvenido, ${res.nombre}`)
      navigate('/mis-solicitudes', { replace: true })
    } catch {
      toast.error('El código es incorrecto o ha expirado.')
    } finally {
      setIsProcessing(false)
    }
  }

  const onLoginStaff = async (data: StaffForm) => {
    setIsProcessing(true)
    try {
      const res = await login({ email: data.email, password: data.password })
      if (res.debeCambiarPassword) {
        toast('Debés cambiar tu contraseña', { icon: '🔑' })
      }
      navigate('/dashboard', { replace: true })
    } catch {
      toast.error('Credenciales incorrectas o acceso denegado.')
    } finally {
      setIsProcessing(false)
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-indigo-900 via-indigo-800 to-blue-900 flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md animate-fade-in relative z-10">
        
        {/* Header */}
        <div className="text-center mb-10">
          <div className="inline-flex items-center justify-center w-20 h-20 bg-white/10 backdrop-blur-xl border border-white/20 rounded-3xl mb-6 shadow-2xl">
            <svg className="w-10 h-10 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
                d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
            </svg>
          </div>
          <h1 className="text-4xl font-extrabold text-white tracking-tight">RDAM</h1>
          <p className="text-indigo-200 mt-2 font-medium">Registro Digital de Antecedentes y Multas</p>
        </div>

        {/* Card Contenedor */}
        <div className="bg-white/95 backdrop-blur-md rounded-[2rem] p-8 shadow-[0_20px_60px_-15px_rgba(0,0,0,0.5)] border border-white/20">
          
          {/* ======================= FLUJO CIUDADANO (PASO 1) ======================= */}
          {flow === 'ciudadano_step1' && (
            <div className="animate-fade-in">
              <h2 className="text-2xl font-bold text-gray-800 mb-2">Acceso Ciudadano</h2>
              <p className="text-gray-500 mb-6 text-sm">Ingresá tu correo para recibir un código de acceso sin contraseña.</p>

              <form onSubmit={formCiudadano1.handleSubmit(onSolicitarOtp)} noValidate className="space-y-5">
                <div>
                  <label className="text-sm font-semibold text-gray-700 block mb-1.5" htmlFor="email-ciudadano">
                    Correo Electrónico
                  </label>
                  <input
                    id="email-ciudadano" type="email" placeholder="ejemplo@correo.com"
                    className={`block w-full px-4 py-3 rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 focus:bg-white transition-all shadow-sm ${formCiudadano1.formState.errors.email ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                    {...formCiudadano1.register('email')}
                  />
                  {formCiudadano1.formState.errors.email && <p className="text-sm text-red-500 mt-1 font-medium">{formCiudadano1.formState.errors.email.message}</p>}
                </div>

                <button
                  type="submit"
                  disabled={isProcessing}
                  className="w-full bg-primary-600 hover:bg-primary-700 text-white font-semibold py-3.5 px-4 rounded-xl shadow-lg shadow-primary-500/30 transition-all hover:-translate-y-0.5"
                >
                  {isProcessing ? 'Enviando código...' : 'Obtener código de acceso'}
                </button>
              </form>

              <div className="mt-6 flex flex-col items-center gap-3 text-sm text-center border-t border-gray-100 pt-6">
                <Link to="/registro" className="text-primary-600 font-semibold hover:text-primary-800 transition-colors">
                  ¿No tenés cuenta? Registrate aquí
                </Link>
                <button 
                  onClick={() => setFlow('staff')}
                  className="text-gray-500 font-medium hover:text-gray-800 transition-colors"
                >
                  Soy Personal del RDAM (Acceso con clave)
                </button>
              </div>
            </div>
          )}

          {/* ======================= FLUJO CIUDADANO (PASO 2) ======================= */}
          {flow === 'ciudadano_step2' && (
            <div className="animate-fade-in text-center">
              <div className="w-16 h-16 bg-blue-50 rounded-full flex items-center justify-center mx-auto mb-4 text-blue-600">
                <svg className="w-8 h-8" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                </svg>
              </div>
              <h2 className="text-2xl font-bold text-gray-800 mb-2">Revisá tu correo</h2>
              <p className="text-gray-500 mb-6 text-sm px-4">
                Hemos enviado un código de 6 dígitos a <br/>
                <strong className="text-gray-800">{citizenEmail}</strong>
              </p>

              <form onSubmit={formCiudadano2.handleSubmit(onValidarOtp)} noValidate className="space-y-6">
                <div>
                  <input
                    autoFocus
                    type="text" 
                    maxLength={6}
                    placeholder="123456"
                    className={`block w-full px-4 py-4 text-center text-3xl tracking-[0.5em] font-bold rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 focus:bg-white transition-all shadow-sm ${formCiudadano2.formState.errors.otp ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                    {...formCiudadano2.register('otp')}
                  />
                  {formCiudadano2.formState.errors.otp && <p className="text-sm text-red-500 mt-2 font-medium">{formCiudadano2.formState.errors.otp.message}</p>}
                </div>

                <div className="flex gap-3">
                  <button
                    type="button"
                    onClick={() => setFlow('ciudadano_step1')}
                    className="w-1/3 bg-gray-100 hover:bg-gray-200 text-gray-700 font-semibold py-3 px-4 rounded-xl transition-all"
                  >
                    Volver
                  </button>
                  <button
                    type="submit"
                    disabled={isProcessing}
                    className="w-2/3 bg-primary-600 hover:bg-primary-700 text-white font-semibold py-3 px-4 rounded-xl shadow-lg shadow-primary-500/30 transition-all hover:-translate-y-0.5"
                  >
                    {isProcessing ? 'Verificando...' : 'Ingresar'}
                  </button>
                </div>
              </form>
            </div>
          )}

          {/* ======================= FLUJO PERSONAL (STAFF) ======================= */}
          {flow === 'staff' && (
            <div className="animate-fade-in">
              <h2 className="text-2xl font-bold text-gray-800 mb-2">Acceso Personal</h2>
              <p className="text-gray-500 mb-6 text-sm">Ingreso exclusivo para Revisores y Administradores.</p>

              <form onSubmit={formStaff.handleSubmit(onLoginStaff)} noValidate className="space-y-5">
                <div>
                  <label className="text-sm font-semibold text-gray-700 block mb-1.5" htmlFor="email-staff">Email institucional</label>
                  <input
                    id="email-staff" type="email" placeholder="admin@rdam.gob.ar"
                    className={`block w-full px-4 py-3 rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-gray-800 focus:border-gray-800 focus:bg-white transition-all shadow-sm ${formStaff.formState.errors.email ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                    {...formStaff.register('email')}
                  />
                  {formStaff.formState.errors.email && <p className="text-sm text-red-500 mt-1 font-medium">{formStaff.formState.errors.email.message}</p>}
                </div>

                <div>
                  <label className="text-sm font-semibold text-gray-700 block mb-1.5" htmlFor="password-staff">Contraseña</label>
                  <input
                    id="password-staff" type="password" placeholder="••••••••"
                    className={`block w-full px-4 py-3 rounded-xl border bg-gray-50 text-gray-900 focus:ring-2 focus:ring-gray-800 focus:border-gray-800 focus:bg-white transition-all shadow-sm ${formStaff.formState.errors.password ? 'border-red-500 ring-4 ring-red-50' : 'border-gray-200'}`}
                    {...formStaff.register('password')}
                  />
                  {formStaff.formState.errors.password && <p className="text-sm text-red-500 mt-1 font-medium">{formStaff.formState.errors.password.message}</p>}
                </div>

                <button
                  type="submit"
                  disabled={isProcessing}
                  // Para staff usamos un color más neutro / corporativo
                  className="w-full bg-gray-900 hover:bg-black text-white font-semibold py-3.5 px-4 rounded-xl shadow-lg transition-all hover:-translate-y-0.5"
                >
                  {isProcessing ? 'Validando...' : 'Iniciar Sesión'}
                </button>
              </form>

              <div className="mt-6 text-center border-t border-gray-100 pt-6">
                <button 
                  onClick={() => setFlow('ciudadano_step1')}
                  className="text-primary-600 font-semibold hover:text-primary-800 transition-colors text-sm"
                >
                  ← Volver a Ingreso de Ciudadanos
                </button>
              </div>
            </div>
          )}

        </div>
      </div>

      {/* Background Decorativo Abstracto */}
      <div className="fixed inset-0 overflow-hidden pointer-events-none -z-10">
        <div className="absolute top-[-10%] left-[-10%] w-[50vw] h-[50vw] rounded-full bg-blue-500/20 blur-[120px] mix-blend-screen" />
        <div className="absolute bottom-[-10%] right-[-10%] w-[50vw] h-[50vw] rounded-full bg-purple-500/20 blur-[120px] mix-blend-screen" />
      </div>

    </div>
  )
}
