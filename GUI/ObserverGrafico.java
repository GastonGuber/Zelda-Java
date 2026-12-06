package GUI;

import java.awt.Color;
import java.awt.Point;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.HashMap;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

import Logica.Observer;
import Logica.Entidades.Entidad;

public class ObserverGrafico extends JLabel implements Observer {

	private static final long serialVersionUID = 1L;
	// Las imagenes ya escaladas se guardan para no leerlas del disco en cada cambio de sprite.
	private static final Map<String, ImageIcon> CACHE_ICONOS = new HashMap<String, ImageIcon>();

	protected Entidad entidad;
	protected String rutaActual;
	protected int estadoActual = -1;
	protected boolean espejadoActual;

	public ObserverGrafico(Entidad entidad) {
		super();
		this.entidad = entidad;
		actualizar();
	}

	public Entidad getEntidad() {
		return entidad;
	}

	public void actualizar() {
		if (entidad.estaDestruido()) {
			setVisible(false);
			return;
		}
		actualizarImagen();
		actualizarPosicion();
	}

	protected void actualizarImagen() {
		String ruta = entidad.getSprite().getRutaImagenActual();
		int nuevoEstado = entidad.getSprite().getEstadoActual();
		boolean espejado = entidad.getSprite().getEspejadoHorizontal();
		if (ruta.equals(rutaActual) && nuevoEstado == estadoActual && espejado == espejadoActual) {
			return;
		}
		Rectangle region = entidad.getSprite().getRegionActual();
		String clave = ruta + "|" + region + "|" + entidad.getSprite().getFactorEscala() + "|" + espejado;
		ImageIcon icono = CACHE_ICONOS.get(clave);
		if (icono == null) {
			icono = crearIcono(ruta, region, espejado);
			CACHE_ICONOS.put(clave, icono);
		}
		setIcon(icono);
		rutaActual = ruta;
		estadoActual = nuevoEstado;
		espejadoActual = espejado;
	}

	protected ImageIcon crearIcono(String ruta, Rectangle region, boolean espejado) {
		URL recurso = getClass().getClassLoader().getResource(ruta);
		if (recurso == null) {
			throw new IllegalStateException("No se encontro la imagen: " + ruta);
		}
		if (region == null) {
			int factor = entidad.getSprite().getFactorEscala();
			if (factor > 1 || espejado) {
				try {
					BufferedImage imagen = escalar(ImageIO.read(recurso), factor);
					return new ImageIcon(espejado ? espejar(imagen) : imagen);
				} catch (IOException e) {
					throw new IllegalStateException("No se pudo cargar la imagen: " + recurso, e);
				}
			}
			return new ImageIcon(recurso);
		}
		BufferedImage imagen = cargarFotograma(recurso, region);
		return new ImageIcon(espejado ? espejar(imagen) : imagen);
	}

	protected BufferedImage cargarFotograma(URL recurso, Rectangle region) {
		try {
			BufferedImage hoja = ImageIO.read(recurso);
			BufferedImage fotograma = hoja.getSubimage(region.x, region.y, region.width, region.height);
			Color transparente = entidad.getSprite().getColorTransparente();
			BufferedImage resultado = escalar(fotograma, entidad.getSprite().getFactorEscala());

			if (transparente != null) {
				int rgbTransparente = transparente.getRGB() & 0x00FFFFFF;
				for (int y = 0; y < resultado.getHeight(); y++) {
					for (int x = 0; x < resultado.getWidth(); x++) {
						if ((resultado.getRGB(x, y) & 0x00FFFFFF) == rgbTransparente) {
							resultado.setRGB(x, y, 0x00000000);
						}
					}
				}
			}
			return resultado;
		} catch (IOException e) {
			throw new IllegalStateException("No se pudo cargar la imagen: " + recurso, e);
		}
	}

	protected BufferedImage escalar(BufferedImage imagen, int factor) {
		if (factor < 1) {
			throw new IllegalArgumentException("El factor de escala debe ser positivo");
		}
		BufferedImage resultado = new BufferedImage(
				imagen.getWidth() * factor,
				imagen.getHeight() * factor,
				BufferedImage.TYPE_INT_ARGB);
		Graphics2D graficos = resultado.createGraphics();
		graficos.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		graficos.drawImage(imagen, 0, 0, resultado.getWidth(), resultado.getHeight(), null);
		graficos.dispose();
		return resultado;
	}

	protected BufferedImage espejar(BufferedImage imagen) {
		BufferedImage resultado = new BufferedImage(
				imagen.getWidth(), imagen.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D graficos = resultado.createGraphics();
		graficos.drawImage(imagen, imagen.getWidth(), 0,
				-imagen.getWidth(), imagen.getHeight(), null);
		graficos.dispose();
		return resultado;
	}

	protected void actualizarPosicion() {
		int ancho = getIcon().getIconWidth();
		int alto = getIcon().getIconHeight();
		// Si la imagen es mas grande que la entidad, se corre para que el cuerpo quede en su lugar.
		Point desplazamiento = entidad.getSprite().getDesplazamientoActual();
		int factor = entidad.getSprite().getFactorEscala();
		setBounds(entidad.getX() - desplazamiento.x * factor, entidad.getY() - desplazamiento.y * factor, ancho, alto);
	}
}
