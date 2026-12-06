package Datos.ExcepcionesNivel;

public class FormatoInvalidoException extends RuntimeException {

	public FormatoInvalidoException(String mensaje) {
		super(mensaje);
	}

	public FormatoInvalidoException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}
}
