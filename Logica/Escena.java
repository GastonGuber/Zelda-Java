package Logica;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import Logica.Colisiones.Hitbox;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;

public class Escena {

	private static final int TAMANIO_CELDA = 48;
	private static final double PROBABILIDAD_RUPIA = 0.70;

	protected List<Entidad> entidades;
	protected FabricaEntidades fabricaEntidades;
	protected Link link;
	protected int limiteX;
	protected int limiteY;
	protected int puntoSpawnX;
	protected int puntoSpawnY;

	public Escena() {
		this(Integer.MAX_VALUE, Integer.MAX_VALUE, 0, 0);
	}

	public Escena(int limiteX, int limiteY, int puntoSpawnX, int puntoSpawnY) {
		if (limiteX < 0 || limiteY < 0) {
			throw new IllegalArgumentException("Los limites de la escena no pueden ser negativos");
		}
		if (puntoSpawnX < 0 || puntoSpawnX > limiteX || puntoSpawnY < 0 || puntoSpawnY > limiteY) {
			throw new IllegalArgumentException("El punto de spawn debe estar dentro de la escena");
		}
		this.entidades = new CopyOnWriteArrayList<Entidad>();
		this.limiteX = limiteX;
		this.limiteY = limiteY;
		this.puntoSpawnX = puntoSpawnX;
		this.puntoSpawnY = puntoSpawnY;
	}

	public void agregarEntidad(Entidad entidad) {
		entidad.setEscena(this);
		entidades.add(entidad);
	}

	public void quitarEntidad(Entidad entidad) {
		if (entidades.remove(entidad)) {
			entidad.setEscena(null);
		}
		if (entidad == link) {
			link = null;
		}
	}

	public void agregarLink(Link link) {
		this.link = link;
		agregarEntidad(link);
	}

	public Link getLink() {
		return link;
	}

	public FabricaEntidades getFabricaEntidades() {
		return fabricaEntidades;
	}

	public void enemigoDerrotado(int x, int y) {
		if (link.contarEnemigoDerrotado()) {
			agregarEntidad(fabricaEntidades.crearBellota(x, y));
		}
	}

	public void setFabricaEntidades(FabricaEntidades fabricaEntidades) {
		this.fabricaEntidades = fabricaEntidades;
	}

	public void soltarConsumible(int x, int y) {
		Entidad consumible;
		if (Math.random() <= PROBABILIDAD_RUPIA) {
			consumible = fabricaEntidades.crearRupia(x, y);
		} else {
			consumible = fabricaEntidades.crearCorazon(x, y);
		}
		agregarEntidad(consumible);
	}

	public List<Entidad> getEntidades() {
		return entidades;
	}

	public boolean contienePosicion(int x, int y) {
		return x >= 0 && x <= limiteX && y >= 0 && y <= limiteY;
	}

	public void resolverChoquesIniciadosPor(Entidad entidad) {
		if (entidad.estaDestruido()) {
			return;
		}
		for (Entidad otra : entidades) {
			if (otra != entidad && !otra.estaDestruido()
					&& entidad.getHitbox().intersectaCon(otra.getHitbox())) {
				entidad.chocar(otra);
			}
		}
	}

	public void quitarDestruidas() {
		for (Entidad entidad : entidades) {
			if (entidad.estaDestruido()) {
				quitarEntidad(entidad);
			}
		}
	}

	public int getLimiteX() {
		return limiteX;
	}

	public int getLimiteY() {
		return limiteY;
	}

	public int getPuntoSpawnX() {
		return puntoSpawnX;
	}

	public int getPuntoSpawnY() {
		return puntoSpawnY;
	}

	public List<Entidad> obtenerEntidadesEn(Hitbox hitbox) {
		List<Entidad> resultado = new ArrayList<Entidad>();

		for (Entidad entidad : entidades) {
			if (!entidad.estaDestruido()
					&& hitbox.intersectaCon(entidad.getHitbox())) {
				resultado.add(entidad);
			}
		}

		return resultado;
	}

	public static int getTamanioCelda() {
		return TAMANIO_CELDA;
	}
}
