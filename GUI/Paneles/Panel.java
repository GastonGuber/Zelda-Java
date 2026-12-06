package GUI.Paneles;

import javax.swing.JPanel;

import GUI.Controladores.ControladorVistas;

public abstract class Panel extends JPanel {

	private static final long serialVersionUID = 1L;

	protected static final int TAMANIO_CELDA = 48;
	protected static final int ANCHO = 16 * TAMANIO_CELDA;
	protected static final int ALTO = 11 * TAMANIO_CELDA;

	protected ControladorVistas controlador_vistas;

	protected Panel(ControladorVistas controlador_vistas) {
		this.controlador_vistas = controlador_vistas;
	}

	// Tamanio en pixeles de una celda en pantalla.
	public static int getTamanioCelda() {
		return TAMANIO_CELDA;
	}
}
