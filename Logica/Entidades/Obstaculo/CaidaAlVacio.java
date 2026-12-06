package Logica.Entidades.Obstaculo;

import Logica.Entidades.Entidad;
import Logica.Entidades.Link;

public class CaidaAlVacio extends Entidad implements Obstaculo {

	protected float danio;

	public CaidaAlVacio(int x, int y) {
		super(x, y);
		danio = 0.5f;
	}

	public boolean esDestruible() {
		return false;
	}

	public void aplicarEfecto(Link linkJugador) {
		linkJugador.caerAlVacio(danio);
	}

	public void afectar(Link link) {
		aplicarEfecto(link);
	}
}
