package Logica.Entidades.Obstaculo;

import Logica.Entidades.Link;

public interface Obstaculo {
	public boolean esDestruible();
	public void aplicarEfecto(Link linkJugador);
	public void recibirImpacto();
}
