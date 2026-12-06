package Logica;

public class Nivel {

	private static final String TEMA_BASE = "";

	protected String nombre;
	protected String rutaArchivo;
	protected String tema;

	public Nivel(String nombre, String rutaArchivo, String tema) {
		this.nombre = nombre;
		this.rutaArchivo = rutaArchivo;
		this.tema = tema;
	}

	public String getNombre() {
		return nombre;
	}

	public String getRutaArchivo() {
		return rutaArchivo;
	}

	public String getTema() {
		return tema;
	}

	public static String getTemaBase() {
		return TEMA_BASE;
	}
}
