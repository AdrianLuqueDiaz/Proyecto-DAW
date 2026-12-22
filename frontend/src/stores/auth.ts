import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
  state: () => {
    const memoriaGuardada = localStorage.getItem('bithub_auth')
    const datosPrevios = memoriaGuardada ? JSON.parse(memoriaGuardada) : null

    return {
      token: datosPrevios?.token || null as string | null,
      jugador: datosPrevios?.jugador || null as string | null,
      bytes: datosPrevios?.bytes || 0,
      partidasJugadas: datosPrevios?.partidasJugadas || 0,
      isAuthenticated: datosPrevios?.isAuthenticated || false,
      rol: datosPrevios?.rol || null as string | null 
    }
  },
  
  actions: {
    setUsuarioLogin(usuario: any) {
      this.token = usuario.token
      this.jugador = usuario.alias
      this.bytes = usuario.saldoBytes || 0 
      this.partidasJugadas = usuario.partidasJugadas || 0
      this.rol = usuario.rol             
      this.isAuthenticated = true
      
      this.guardarEnLocal()
    },

    guardarEnLocal() {
      localStorage.setItem('bithub_auth', JSON.stringify({
        token: this.token,
        jugador: this.jugador,
        bytes: this.bytes,
        partidasJugadas: this.partidasJugadas,
        isAuthenticated: this.isAuthenticated,
        rol: this.rol
      }))
    },
    
    logout() {
      if (this.token) {
        fetch(`${import.meta.env.VITE_API_BASE_URL}/usuarios/logout`, {
          method: 'POST',
          headers: { Authorization: `Bearer ${this.token}` }
        }).catch(() => {})
      }

      this.limpiarSesion()
    },

    limpiarSesion() {
      this.token = null
      this.jugador = null
      this.bytes = 0
      this.partidasJugadas = 0
      this.isAuthenticated = false
      this.rol = null
      
      localStorage.removeItem('bithub_auth')
    }
  }
})
