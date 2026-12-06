package Logica.Entidades.Obstaculo.ObstaculoImpasable;

import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Logica.Entidades.Enemigos.Enemigo;
import Logica.Entidades.Enemigos.EnemigoCaminante.Proyectil;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class Agua extends Entidad implements ObstaculoImpasable {

	private static final long PERIODO_SONIDO_CHOQUE_MS = 500L;
	private long ultimoSonidoChoque;

	public Agua(int x, int y) {
		super(x, y);
	}

	public boolean esDestruible() {
		return false;
	}

	public void aplicarEfecto(Link linkJugador) {
	}

	public void afectar(Link link) {
		long ahora = System.currentTimeMillis();
		if (ahora - ultimoSonidoChoque >= PERIODO_SONIDO_CHOQUE_MS) {
			GestorSonido.reproducir(Sonido.getBump());
			ultimoSonidoChoque = ahora;
		}
		link.retroceder();
		aplicarEfecto(link);
	}

	public void afectar(Enemigo enemigo) {
		enemigo.revertirPosicion();
		enemigo.reaccionarABloqueo();
	}

	public void afectar(Proyectil proyectil) {
		proyectil.desactivar();
	}
}
