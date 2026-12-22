import { useAuthStore } from '../stores/auth'

const API_URL = import.meta.env.VITE_API_BASE_URL

// fetch con el token del usuario, si la sesion ha caducado vuelve al login
export const llamarApi = async (ruta: string, opciones: RequestInit = {}) => {
  const auth = useAuthStore()

  const cabeceras = new Headers(opciones.headers)
  if (auth.token) cabeceras.set('Authorization', `Bearer ${auth.token}`)

  const respuesta = await fetch(`${API_URL}${ruta}`, { ...opciones, headers: cabeceras })

  if (respuesta.status === 401) {
    auth.limpiarSesion()
    window.location.href = '/login'
  }

  return respuesta
}
