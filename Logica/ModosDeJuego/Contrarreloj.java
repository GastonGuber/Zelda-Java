package Logica.ModosDeJuego;

public class Contrarreloj extends ModoJuego {
	protected int tiempoLimite;
	protected volatile int tiempoTranscurrido;

	public Contrarreloj(int tiempoLimite) {
		super("Contrarreloj");
		if (tiempoLimite <= 0) {
			throw new IllegalArgumentException("El tiempo limite debe ser positivo");
		}
		this.tiempoLimite = tiempoLimite;
	}

	@Override
	public void iniciar() {
		tiempoTranscurrido = 0;
	}

	@Override
	public boolean completarNivel() {
		return !tiempoAgotado();
	}

	@Override
	public void actualizar() {
		if (!tiempoAgotado()) {
			actualizarTiempo();
		}
	}

	public void actualizarTiempo() {
		tiempoTranscurrido++;
	}

	public boolean tiempoAgotado() {
		return tiempoTranscurrido >= tiempoLimite;
	}

	public void descontarSegundo() {
		actualizar();
	}

	@Override
	public boolean partidaTerminada() {
		return super.partidaTerminada() || tiempoAgotado();
	}

	@Override
	public int getTiempoRestante() {
		return Math.max(0, tiempoLimite - tiempoTranscurrido);
	}

	@Override
	public String getMensajeFinPartida() {
		if (esVictoria()) {
			return super.getMensajeFinPartida();
		}
		return "Se agotó el tiempo. No completaste el nivel a tiempo.";
	}
}
