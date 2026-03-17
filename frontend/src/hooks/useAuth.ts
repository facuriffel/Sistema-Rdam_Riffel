import { useAuthContext } from '@/contexts/AuthContext'

/**
 * Hook principal de autenticación.
 * Alias conveniente de useAuthContext.
 */
export const useAuth = () => useAuthContext()
