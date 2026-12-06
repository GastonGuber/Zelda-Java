package Datos.Nivel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import Datos.Recursos;
import Datos.ExcepcionesNivel.FormatoInvalidoException;
import Datos.ExcepcionesNivel.SimboloDesconocidoException;
import Datos.ExcepcionesNivel.SpawnInvalidoException;

public class CargarNivel {

	private static final int FILAS = 11;
	private static final int COLUMNAS = 16;
	private static final int FILAS_NIVEL = 2;
	private static final int COLUMNAS_NIVEL = 2;

	protected static final String SIMBOLOS_VALIDOS = ".LXAPVSMEOZTWJHRBCFSG";
	protected static final char SPAWN_LINK = 'L';

	public char[][][][] cargar_nivel(String ruta_archivo) {
		List<String> lineas = leer_lineas(ruta_archivo);
		validar_que_no_este_vacio(lineas);
		char[][][][] nivel = new char[FILAS_NIVEL][COLUMNAS_NIVEL][][];
		int indice = 0;
		int escenas_cargadas = 0;
		int cantidad_spawns = 0;

		while (indice < lineas.size()) {
			if (lineas.get(indice).trim().isEmpty()) {
				indice++;
				continue;
			}

			String posicion = lineas.get(indice);
			if (!posicion.matches("[01]x[01]")) {
				throw new FormatoInvalidoException("Posicion de escena invalida en la linea " + (indice + 1) + ": " + posicion + ". Se esperaba XxX con indices 0 o 1.");
			}
			int fila_nivel = posicion.charAt(0) - '0';
			int columna_nivel = posicion.charAt(2) - '0';
			if (nivel[fila_nivel][columna_nivel] != null) {
				throw new FormatoInvalidoException("La escena " + posicion + " esta repetida.");
			}
			indice++;
			if (lineas.size() - indice < FILAS) {
				throw new FormatoInvalidoException("La escena " + posicion + " debe tener " + FILAS + " filas.");
			}
			List<String> filas = lineas.subList(indice, indice + FILAS);
			validar_cantidad_de_filas(filas);
			validar_ancho_de_filas(filas);
			char[][] escena = armar_matriz(filas);
			validar_simbolos(escena);
			cantidad_spawns += contar_spawn_de_link(escena);
			nivel[fila_nivel][columna_nivel] = escena;
			escenas_cargadas++;
			indice += FILAS;
		}

		if (escenas_cargadas != FILAS_NIVEL * COLUMNAS_NIVEL) {
			throw new FormatoInvalidoException("El nivel debe contener las cuatro escenas (0x0, 0x1, 1x0 y 1x1). Se encontraron " + escenas_cargadas + ".");
		}
		if (cantidad_spawns != 1) {
			throw new SpawnInvalidoException(cantidad_spawns);
		}
		return nivel;
	}

	protected List<String> leer_lineas(String ruta_archivo) {
		List<String> filas = new ArrayList<String>();
		try {
			BufferedReader lector = abrir_lector(ruta_archivo);
			try {
				String linea = lector.readLine();
				while (linea != null) {
					filas.add(linea);
					linea = lector.readLine();
				}
			} finally {
				lector.close();
			}
		} catch (IOException excepcion) {
			throw new FormatoInvalidoException("No se pudo leer el archivo de nivel: " + ruta_archivo, excepcion);
		}
		return filas;
	}

	protected BufferedReader abrir_lector(String ruta_archivo) throws IOException {
		InputStream archivo = Recursos.abrir(ruta_archivo);
		InputStreamReader lector_caracteres = new InputStreamReader(archivo, StandardCharsets.UTF_8);
		BufferedReader lector = new BufferedReader(lector_caracteres);
		return lector;
	}

	protected char[][] armar_matriz(List<String> filas) {
		char[][] matriz = new char[FILAS][COLUMNAS];
		for(int fila = 0; fila < FILAS; fila++) {
			String contenido = filas.get(fila);
			for(int columna = 0; columna < COLUMNAS; columna++) {
				matriz[fila][columna] = contenido.charAt(columna);
			}
		}
		return matriz;
	}

	protected void validar_que_no_este_vacio(List<String> filas) {
		if (!contiene_contenido(filas)) {
			throw new FormatoInvalidoException("El archivo de nivel esta vacio.");
		}
	}

	protected boolean contiene_contenido(List<String> filas) {
		boolean tiene_contenido = false;
		for(String fila : filas) {
			if (!fila.trim().isEmpty()) {
				tiene_contenido = true;
			}
		}
		return tiene_contenido;
	}

	protected void validar_cantidad_de_filas(List<String> filas) {
		if (filas.size() != FILAS) {
			throw new FormatoInvalidoException("El nivel debe tener " + FILAS + " filas y se encontraron " + filas.size() + ".");
		}
	}

	protected void validar_ancho_de_filas(List<String> filas) {
		for(int indice = 0; indice < filas.size(); indice++) {
			String fila = filas.get(indice);
			int numero_de_fila = indice + 1;
			if (fila.length() != COLUMNAS) {
				throw new FormatoInvalidoException("La fila " + numero_de_fila + " tiene " + fila.length() + " columnas y se esperaban " + COLUMNAS + ".");
			}
		}
	}

	protected void validar_simbolos(char[][] matriz) {
		for(int fila = 0; fila < FILAS; fila++) {
			for(int columna = 0; columna < COLUMNAS; columna++) {
				char simbolo = matriz[fila][columna];
				if (SIMBOLOS_VALIDOS.indexOf(simbolo) < 0) {
					throw new SimboloDesconocidoException(simbolo, fila + 1, columna + 1);
				}
			}
		}
	}

	protected void validar_spawn_de_link(char[][] matriz) {
		int cantidad = contar_spawn_de_link(matriz);
		if (cantidad != 1) {
			throw new SpawnInvalidoException(cantidad);
		}
	}

	protected int contar_spawn_de_link(char[][] matriz) {
		int cantidad = 0;
		for(int fila = 0; fila < FILAS; fila++) {
			for(int columna = 0; columna < COLUMNAS; columna++) {
				if (matriz[fila][columna] == SPAWN_LINK) {
					cantidad++;
				}
			}
		}
		return cantidad;
	}

	public static int getFilas() {
		return FILAS;
	}

	public static int getColumnas() {
		return COLUMNAS;
	}

	public static int getFilasNivel() {
		return FILAS_NIVEL;
	}

	public static int getColumnasNivel() {
		return COLUMNAS_NIVEL;
	}
}
