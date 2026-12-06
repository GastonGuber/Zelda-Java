package Datos.ExcepcionesNivel;

public class SpawnInvalidoException extends RuntimeException {

	protected int cantidad_encontrada;

	public SpawnInvalidoException(int cantidad_encontrada) {
		super("El nivel debe contener exactamente un spawn de Link (L). Se encontraron " + cantidad_encontrada + ".");
		this.cantidad_encontrada = cantidad_encontrada;
	}

	public int get_cantidad_encontrada() {
		return cantidad_encontrada;
	}
}
