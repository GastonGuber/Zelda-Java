package GUI.Controladores;

import java.awt.event.KeyListener;

import Logica.Entidades.Link;

/**
 * Contrato para los controladores que reciben la entrada del jugador.
 */
public interface ControladorJuego extends KeyListener {
	public void controlar(Link link);
}
