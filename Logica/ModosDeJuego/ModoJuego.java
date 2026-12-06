package Logica.ModosDeJuego;


public abstract class ModoJuego {
	protected String nombre;
	protected volatile boolean nivelCompletado;

	protected ModoJuego(String nombre) {
		this.nombre = nombre;
	}

	public String getNombre() {
		return nombre;
	}

	public abstract void actualizar();

	public abstract void iniciar();

	public abstract boolean completarNivel();

	public void reiniciarEstadoNivel() {
		nivelCompletado = false;
	}

	public void marcarNivelCompletado() {
		nivelCompletado = completarNivel();
	}

	public void notificarDanio() {
	}

	public boolean partidaTerminada() {
		return nivelCompletado;
	}

	public boolean esVictoria() {
		return nivelCompletado;
	}

	public int getTiempoRestante() {
		return -1;
	}

	public String getMensajeFinPartida() {
		if (esVictoria()) {
			return "¡Completaste los dos niveles!";
		} else {
			return "Partida finalizada.";
		}
	}
}
