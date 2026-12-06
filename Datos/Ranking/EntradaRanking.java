package Datos.Ranking;

/**
 * Un puesto del ranking: nombre del jugador, puntaje obtenido y modo en que lo hizo.
 */
public class EntradaRanking {

	protected String nombre;
	protected int puntaje;
	protected String modo;

	public EntradaRanking(String nombre, int puntaje, String modo) {
		this.nombre = nombre;
		this.puntaje = puntaje;
		this.modo = modo;
	}

	public String getNombre() {
		return nombre;
	}

	public int getPuntaje() {
		return puntaje;
	}

	public String getModo() {
		return modo;
	}
}
