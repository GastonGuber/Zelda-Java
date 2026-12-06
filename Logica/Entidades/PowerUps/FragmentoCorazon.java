package Logica.Entidades.PowerUps;

import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class FragmentoCorazon extends Entidad implements PowerUp {

	public FragmentoCorazon() {
		super(0, 0);
	}

	@Override
	public void aplicarEfecto(Link linkJugador) {
		linkJugador.agregarFragmentoCorazon();
		GestorSonido.reproducir(Sonido.getItemGet());
	}

	@Override
	public int getPuntaje() {
		return 300;
	}

	@Override
	public void afectar(Link link) {
		link.getPower(this);
		destruir();
	}
}
