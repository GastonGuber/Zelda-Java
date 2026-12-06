package Datos.Ranking;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Top 5 de puntajes de cada modo de juego. Se guarda en un archivo de texto
 * (una linea "modo;nombre;puntaje" por puesto) para que no se pierda al cerrar el juego.
 */
public class Ranking{

	private static final int CANTIDAD_PUESTOS = 5;
	protected static final String RUTA_ARCHIVO = "Datos/Ranking/ranking.txt";
	protected static final String SEPARADOR = ";";

	protected List<EntradaRanking> entradas;

	public Ranking() {
		entradas = new ArrayList<EntradaRanking>();
		cargar();
	}

	public List<EntradaRanking> getTop(String modo) {
		List<EntradaRanking> top = new ArrayList<EntradaRanking>();
		for (EntradaRanking entrada : entradas) {
			if (entrada.getModo().equals(modo)) {
				int posicion = 0;
				while (posicion < top.size() && top.get(posicion).getPuntaje() >= entrada.getPuntaje()) {
					posicion++;
				}
				top.add(posicion, entrada);
			}
		}
		while (top.size() > CANTIDAD_PUESTOS) {
			top.remove(top.size() - 1);
		}
		return top;
	}

	public boolean entraEnTop(String modo, int puntaje) {
		if (puntaje <= 0) {
			return false;
		}
		List<EntradaRanking> top = getTop(modo);
		return top.size() < CANTIDAD_PUESTOS || puntaje > top.get(top.size() - 1).getPuntaje();
	}

	public EntradaRanking agregar(String nombre, int puntaje, String modo) {
		String nombreLimpio = nombre.replace(SEPARADOR, " ").trim();
		if (nombreLimpio.isEmpty()) {
			nombreLimpio = "LINK";
		}
		EntradaRanking nueva = new EntradaRanking(nombreLimpio, puntaje, modo);
		entradas.add(nueva);
		List<EntradaRanking> quedan = new ArrayList<EntradaRanking>();
		for (EntradaRanking entrada : entradas) {
			if (!quedan.contains(entrada) && getTop(entrada.getModo()).contains(entrada)) {
				quedan.add(entrada);
			}
		}
		entradas = quedan;
		guardar();
		return nueva;
	}

	protected void cargar() {
		File archivo = archivoRanking();
		if (!archivo.exists()) {
			return;
		}
		BufferedReader lector = null;
		try {
			lector = new BufferedReader(new FileReader(archivo));
			String linea;
			while ((linea = lector.readLine()) != null) {
				String[] partes = linea.split(SEPARADOR);
				if (partes.length == 3) {
					try {
						entradas.add(new EntradaRanking(partes[1], Integer.parseInt(partes[2].trim()), partes[0]));
					} catch (NumberFormatException excepcion) {
					}
				}
			}
		} catch (IOException excepcion) {
			System.err.println("No se pudo leer el ranking: " + excepcion.getMessage());
		} finally {
			cerrar(lector);
		}
	}

	protected void guardar() {
		File archivo = archivoRanking();
		archivo.getParentFile().mkdirs();
		BufferedWriter escritor = null;
		try {
			escritor = new BufferedWriter(new FileWriter(archivo));
			for (EntradaRanking entrada : entradas) {
				escritor.write(entrada.getModo() + SEPARADOR + entrada.getNombre() + SEPARADOR + entrada.getPuntaje());
				escritor.newLine();
			}
		} catch (IOException excepcion) {
			System.err.println("No se pudo guardar el ranking: " + excepcion.getMessage());
		} finally {
			cerrar(escritor);
		}
	}

	// Junto al JAR el ranking se puede guardar. Desde el codigo fuente sigue en la carpeta del proyecto.
	protected File archivoRanking() {
		File archivo = archivoJuntoAlJar();
		if (archivo == null) {
			archivo = new File(RUTA_ARCHIVO);
		}
		if (!archivo.exists()) {
			copiarSemilla(archivo);
		}
		return archivo;
	}

	private File archivoJuntoAlJar() {
		try {
			URL ubicacion = Ranking.class.getProtectionDomain().getCodeSource().getLocation();
			if (ubicacion == null) {
				return null;
			}
			File origen = new File(ubicacion.toURI());
			String nombre = origen.getName().toLowerCase();
			if (origen.isFile() && nombre.endsWith(".jar")) {
				return new File(origen.getParentFile(), RUTA_ARCHIVO);
			}
		} catch (Exception excepcion) {
		}
		return null;
	}

	private void copiarSemilla(File destino) {
		InputStream semilla = Ranking.class.getClassLoader().getResourceAsStream(RUTA_ARCHIVO);
		if (semilla == null) {
			return;
		}
		try {
			File carpeta = destino.getParentFile();
			if (carpeta != null) {
				carpeta.mkdirs();
			}
			Files.copy(semilla, destino.toPath());
		} catch (IOException excepcion) {
			System.err.println("No se pudo crear el ranking inicial: " + excepcion.getMessage());
		} finally {
			cerrar(semilla);
		}
	}

	protected void cerrar(Closeable archivo) {
		if (archivo == null) {
			return;
		}
		try {
			archivo.close();
		} catch (IOException excepcion) {
			System.err.println("No se pudo cerrar el archivo del ranking: " + excepcion.getMessage());
		}
	}

	public static int getCantidadPuestos() {
		return CANTIDAD_PUESTOS;
	}
}
