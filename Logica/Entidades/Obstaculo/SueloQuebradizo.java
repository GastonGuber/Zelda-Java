package Logica.Entidades.Obstaculo;

import GUI.Sprites.Sprite;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;

public class SueloQuebradizo extends Entidad implements Obstaculo {

	private static final long DEMORA_ROTURA_MS = 600L;

	private boolean pisado;
	private boolean roto;
	private long momentoPisado;
	private Sprite spriteCaida;

	public SueloQuebradizo(int x, int y) {
		super(x, y);
	}

	public void setSpriteCaida(Sprite spriteCaida) {
		this.spriteCaida = spriteCaida;
	}

	@Override
	public boolean esDestruible() {
		return true;
	}

	@Override
	public void aplicarEfecto(Link linkJugador) {
		if (!pisado) {
			pisado = true;
			momentoPisado = System.currentTimeMillis();
		}
	}

	@Override
	public void actualizar() {
		if (pisado && System.currentTimeMillis() - momentoPisado >= DEMORA_ROTURA_MS) {
			transformacionEnCaida();
		}
	}

	@Override
	public void recibirImpacto() {
		transformacionEnCaida();
	}

	public CaidaAlVacio transformacionEnCaida() {
		if (roto) {
			return null;
		}
		roto = true;
		CaidaAlVacio caida = new CaidaAlVacio(x, y);
		caida.setSprite(spriteCaida);
		escena.agregarEntidad(caida);
		destruir();
		return caida;
	}

	@Override
	public void afectar(Link link) {
		aplicarEfecto(link);
	}
}
