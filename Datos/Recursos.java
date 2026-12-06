package Datos;

import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Lee archivos del juego desde el classpath (el JAR) y, si no estan ahi,
 * desde la carpeta de trabajo. Asi funciona igual al ejecutarlo con
 * {@code java -jar} o desde el codigo fuente.
 */
public final class Recursos {

	private Recursos() {
	}

	public static InputStream abrir(String ruta) throws IOException {
		String normalizada = normalizar(ruta);
		InputStream enClasspath = Recursos.class.getClassLoader().getResourceAsStream(normalizada);
		if (enClasspath != null) {
			return enClasspath;
		}
		return new FileInputStream(ruta);
	}

	public static ImageIcon icono(String ruta) {
		URL recurso = Recursos.class.getClassLoader().getResource(normalizar(ruta));
		if (recurso != null) {
			return new ImageIcon(recurso);
		}
		return new ImageIcon(ruta);
	}

	public static BufferedImage leerImagen(String ruta) throws IOException {
		InputStream entrada = abrir(ruta);
		try {
			BufferedImage imagen = ImageIO.read(entrada);
			if (imagen == null) {
				throw new IOException("No se pudo leer la imagen: " + ruta);
			}
			return imagen;
		} finally {
			entrada.close();
		}
	}

	private static String normalizar(String ruta) {
		String normalizada = ruta.replace('\\', '/');
		while (normalizada.startsWith("/")) {
			normalizada = normalizada.substring(1);
		}
		return normalizada;
	}
}
