package Logica.Entidades.Enemigos;

import Logica.Entidades.Link;
import Logica.Colisiones.Hitbox;

public interface Enemigo {
	public int getPuntaje();
	public void recibirImpacto();
	public void soltarConsumible();
	public void mover();
	public void colisionarCon(Link l);
	public Hitbox getHitbox();
	public void revertirPosicion();
	public void reaccionarABloqueo();

	default void aplicarContactoConLink(Link link) {
		if (link.estaResolviendoContacto()) {
			return;
		}
		link.setResolviendoContacto(true);
		try {
			link.retroceder();
			if (link.getHitbox().intersectaCon(getHitbox())) {
				link.separarDeHitbox(getHitbox());
				link.getEscena().resolverChoquesIniciadosPor(link);
			}
			if (link.getHitbox().intersectaCon(getHitbox())) {
				revertirPosicion();
				reaccionarABloqueo();
			}
			if (!link.esInvulnerable()) {
				colisionarCon(link);
			}
		} finally {
			link.setResolviendoContacto(false);
		}
	}
}
