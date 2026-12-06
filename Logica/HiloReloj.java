package Logica;

public class HiloReloj extends Thread {
	private volatile boolean enEjecucion;
	private SesionDeJuego sesionActual;

	public HiloReloj(SesionDeJuego sesion) {
		sesionActual = sesion;
		setName("reloj-juego");
		setDaemon(true);
	}

	@Override
	public void run() {
		while (enEjecucion) {
			try {
				Thread.sleep(1000L);
			} catch (InterruptedException excepcion) {
				if (!enEjecucion) {
					return;
				}
			}
			if (enEjecucion) {
				sesionActual.ticTiempo();
			}
		}
	}

	public void iniciar() {
		if (!enEjecucion) {
			enEjecucion = true;
			start();
		}
	}

	public void detener() {
		enEjecucion = false;
		interrupt();
	}
}
