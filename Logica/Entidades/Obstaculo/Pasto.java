package Logica.Entidades.Obstaculo;

import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class Pasto extends Entidad implements Obstaculo {

	protected float reducVelocidad;

	public Pasto(int x, int y) {
		super(x, y);
		reducVelocidad = 0.5f;
	}

	public boolean esDestruible() {
		return true;
	}

	public void aplicarEfecto(Link linkJugador) {
		linkJugador.reducirVelocidad(reducVelocidad);
	}

	public void recibirImpacto() {
		GestorSonido.reproducir(Sonido.getGrassCut());
		destruir();
	}

	public void afectar(Link link) {
		aplicarEfecto(link);
	}
}
