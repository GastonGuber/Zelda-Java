package Logica.Entidades.PowerUps;

import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class ItemEspada extends Entidad implements PowerUp {

	public ItemEspada() {
		super(0, 0);
	}

	public void aplicarEfecto(Link linkJugador) {
		if (linkJugador.getEspada() == null) {
			linkJugador.obtenerEspada();
			GestorSonido.reproducir(Sonido.getItemFoundImportant());
		}
	}

	public int getPuntaje() {
		return 0;
	}

	@Override
	public void afectar(Link link) {
		link.getPower(this);
		destruir();
	}
}
