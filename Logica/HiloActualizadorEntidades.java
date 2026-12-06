package Logica;

public class HiloActualizadorEntidades extends Thread {
	private static final long PERIODO_ACTUALIZACION = 16L;

	private volatile boolean enEjecucion;
	private SesionDeJuego sesionActual;
	private long periodoActualizacion;

	public HiloActualizadorEntidades(SesionDeJuego sesion) {
		sesionActual = sesion;
		periodoActualizacion = PERIODO_ACTUALIZACION;
		setName("actualizador-entidades");
		setDaemon(true);
	}

	@Override
	public void run() {
		while (enEjecucion) {
			sesionActual.actualizarEntidades();
			try {
				Thread.sleep(periodoActualizacion);
			} catch (InterruptedException excepcion) {
				if (!enEjecucion) {
					return;
				}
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
