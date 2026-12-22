import { llamarApi } from './api'

export const registrarPartida = async (nombreJuego: string, puntos: number) => {
    try {
      await llamarApi(`/estadisticas/${encodeURIComponent(nombreJuego)}/registrar?bytesCambiados=${puntos}`, {
        method: 'PUT'
      });
    } catch (error) {
      console.error("Error al guardar estadística:", error);
    }
  };
