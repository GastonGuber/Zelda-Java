package Logica;

import java.util.LinkedList;
import java.util.List;

public class Mapa {
	protected static final int COLUMNAS_ESCENAS = 2;

	protected List<Escena> escenas;
	protected Escena escenaActual;

	public Mapa() {
		escenas = new LinkedList<Escena>();
	}

	public void agregarEscena(Escena escena) {
		Escena nuevaEscena = escena;
		escenas.add(nuevaEscena);
		if (escenaActual == null) {
			escenaActual = nuevaEscena;
		}
	}

	public List<Escena> getEscenas() {
		return escenas;
	}

	public Escena getEscenaActual() {
		return escenaActual;
	}

	public void setEscenaActual(Escena escena) {
		escenaActual = escena;
	}

	public Escena getEscenaVecina(int desplazamientoFila, int desplazamientoColumna) {
		int indice = escenas.indexOf(escenaActual);
		int fila = indice / COLUMNAS_ESCENAS + desplazamientoFila;
		int columna = indice % COLUMNAS_ESCENAS + desplazamientoColumna;
		Escena vecina = null;
		if (fila >= 0 && columna >= 0 && columna < COLUMNAS_ESCENAS) {
			int indiceVecina = fila * COLUMNAS_ESCENAS + columna;
			if (indiceVecina < escenas.size()) {
				vecina = escenas.get(indiceVecina);
			}
		}
		return vecina;
	}

	public void actualizar() {
	}
}
