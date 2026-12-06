package Logica.ModosDeJuego;

public class NoHit extends ModoJuego {
	protected volatile boolean recibirDanio;

	public NoHit() {
		super("No Hit");
	}

	@Override
	public void iniciar() {
		recibirDanio = false;
	}

	@Override
	public void actualizar() {
	}

	@Override
	public void notificarDanio() {
		recibirDanio = true;
	}

	public void recibirDanio() {
		notificarDanio();
	}

	@Override
	public boolean completarNivel() {
		return !recibirDanio;
	}

	@Override
	public boolean partidaTerminada() {
		return super.partidaTerminada() || recibirDanio;
	}

	@Override
	public String getMensajeFinPartida() {
		if (esVictoria()) {
			return super.getMensajeFinPartida();
		}
		return "Recibiste daño. El modo No Hit terminó.";
	}
}
