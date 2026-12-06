package Logica.Entidades.PowerUps;

import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class Rupia extends Entidad implements PowerUp {

	protected int cantidad;

	public Rupia(int cantidad) {
		super(0, 0);
		if (cantidad < 1 || cantidad > 5) {
			throw new IllegalArgumentException("La cantidad de rupias debe estar entre 1 y 5");
		}
		this.cantidad = cantidad;
	}

	@Override
	public void aplicarEfecto(Link linkJugador) {
		linkJugador.agregarRupias(cantidad);
		GestorSonido.reproducir(Sonido.getItemGet());
	}

	@Override
	public int getPuntaje() {
		return cantidad * 10;
	}

	@Override
	public void afectar(Link link) {
		link.getPower(this);
		destruir();
	}
}
