package Datos.ExcepcionesNivel;

public class SimboloDesconocidoException extends RuntimeException {

	protected char simbolo;
	protected int fila;
	protected int columna;

	public SimboloDesconocidoException(char simbolo, int fila, int columna) {
		super("Simbolo desconocido '" + simbolo + "' en la fila " + fila + ", columna " + columna + ".");
		this.simbolo = simbolo;
		this.fila = fila;
		this.columna = columna;
	}

	public char get_simbolo() {
		return simbolo;
	}

	public int get_fila() {
		return fila;
	}

	public int get_columna() {
		return columna;
	}
}
