package Logica.Colisiones;

import Logica.Escena;
import Logica.Entidades.Entidad;

public class CollisionManager {

	public CollisionManager() {
	}

	public void procesarColisiones(Escena escena) {
		for (Entidad a : escena.getEntidades()) {
			if (a.estaDestruido()) {
				continue;
			}
			for (Entidad b : escena.getEntidades()) {
				if (b == a || b.estaDestruido()) {
					continue;
				}
				if (a.getHitbox().intersectaCon(b.getHitbox())) {
					a.chocar(b);
				}
			}
		}
	}
}
