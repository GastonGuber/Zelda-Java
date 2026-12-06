package Logica.Entidades.PowerUps;

import Logica.Entidades.Link;

public interface PowerUp {

	public void aplicarEfecto(Link linkJugador);

	public int getPuntaje();
}
