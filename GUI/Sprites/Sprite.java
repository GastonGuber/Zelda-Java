package GUI.Sprites;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Sprite {

	protected Map<Integer, String> mapeoEstadoImagen;
	protected Map<Integer, Rectangle> mapeoEstadoRegion;
	protected int estadoActual;
	protected int factorEscala;
	protected Color colorTransparente;
	private boolean espejadoHorizontal;
	// Para imagenes mas grandes que la entidad (por ejemplo Link con la espada):
	// en que pixel de la imagen empieza el cuerpo de la entidad.
	protected Map<Integer, Point> mapeoEstadoDesplazamiento = new HashMap<Integer, Point>();

	public Sprite(Map<Integer, String> mapeoEstadoImagen, int estadoActual) {
		this(mapeoEstadoImagen, Collections.<Integer, Rectangle>emptyMap(), estadoActual, 1, null);
	}

	public Sprite(Map<Integer, String> mapeoEstadoImagen, int estadoActual, int factorEscala,
			Color colorTransparente) {
		this(mapeoEstadoImagen, Collections.<Integer, Rectangle>emptyMap(), estadoActual,
				factorEscala, colorTransparente);
	}

	public Sprite(Map<Integer, String> mapeoEstadoImagen, Map<Integer, Rectangle> mapeoEstadoRegion,
			int estadoActual, int factorEscala, Color colorTransparente) {
		this.mapeoEstadoImagen = mapeoEstadoImagen;
		this.mapeoEstadoRegion = mapeoEstadoRegion;
		this.estadoActual = estadoActual;
		this.factorEscala = factorEscala;
		this.colorTransparente = colorTransparente;
	}

	public void setEstadoActual(int estadoActual) {
		this.estadoActual = estadoActual;
	}

	public int getEstadoActual() {
		return estadoActual;
	}

	public String getRutaImagenActual() {
		return mapeoEstadoImagen.get(estadoActual);
	}

	public String getRutaImagen(int estado) {
		return mapeoEstadoImagen.get(estado);
	}

	public Rectangle getRegionActual() {
		return mapeoEstadoRegion.get(estadoActual);
	}

	public int getFactorEscala() {
		return factorEscala;
	}

	public Color getColorTransparente() {
		return colorTransparente;
	}

	public void setDesplazamientos(Map<Integer, Point> desplazamientos) {
		mapeoEstadoDesplazamiento = desplazamientos;
	}

	public Point getDesplazamientoActual() {
		Point desplazamiento = mapeoEstadoDesplazamiento.get(estadoActual);
		return desplazamiento == null ? new Point(0, 0) : desplazamiento;
	}

	public boolean getEspejadoHorizontal() {
		return espejadoHorizontal;
	}

	public void setEspejadoHorizontal(boolean espejadoHorizontal) {
		this.espejadoHorizontal = espejadoHorizontal;
	}

}
