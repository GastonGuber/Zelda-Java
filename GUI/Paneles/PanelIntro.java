package GUI.Paneles;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import GUI.Controladores.ControladorVistas;

public class PanelIntro extends Panel {

	private static final long serialVersionUID = 1L;
	private static final String CARPETA_RECURSOS = "imagenes/intro/";
	private static final int CUADROS_POR_SEGUNDO = 30;
	private static final int CANTIDAD_CUADROS = 1954;
	private static final int DURACION_VIDEO_MS = 65360;
	private static final int ANCHO_VIDEO = 480;
	private static final int ALTO_VIDEO = 432;
	private static final int X_VIDEO = (ANCHO - ANCHO_VIDEO) / 2;
	private static final int Y_VIDEO = (ALTO - ALTO_VIDEO) / 2;

	private final BufferedImage titulo;
	private static final long PERIODO_CUADRO_MS = 15L;
	// Hilo que avanza el video de la introduccion (sin Timer).
	private Thread hiloVideo;
	private volatile boolean reproduciendo;
	private ZipInputStream fotogramas;
	private Clip audio;
	private BufferedImage cuadroActual;
	private int ultimoCuadroLeido = -1;
	private long inicioNs;
	private boolean iniciado;
	private boolean videoFinalizado;

	public PanelIntro(ControladorVistas controladorVistas) {
		super(controladorVistas);
		setPreferredSize(new Dimension(ANCHO, ALTO));
		setBackground(Color.BLACK);
		setFocusable(true);
		titulo = cargarImagen(CARPETA_RECURSOS + "titulo.png");

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"), "continuar");
		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "continuar");
		getActionMap().put("continuar", new AbstractAction() {
			private static final long serialVersionUID = 1L;
			@Override
			public void actionPerformed(ActionEvent evento) {
				continuar();
			}
		});
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent evento) {
				continuar();
			}
		});
	}

	@Override
	public void addNotify() {
		super.addNotify();
		if (iniciado) {
			return;
		}
		iniciado = true;
		fotogramas = abrirFotogramas();
		avanzarHasta(0);
		audio = abrirAudio();
		inicioNs = System.nanoTime();
		if (audio != null) {
			audio.start();
		}
		iniciarHiloVideo();
	}

	@Override
	public void removeNotify() {
		detener();
		super.removeNotify();
	}

	public void detener() {
		reproduciendo = false;
		if (hiloVideo != null) {
			hiloVideo.interrupt();
			hiloVideo = null;
		}
		finalizarVideo();
	}

	private void iniciarHiloVideo() {
		reproduciendo = true;
		hiloVideo = new Thread(new Runnable() {
			public void run() {
				while (reproduciendo) {
					SwingUtilities.invokeLater(new Runnable() {
						public void run() {
							actualizar();
						}
					});
					try {
						Thread.sleep(PERIODO_CUADRO_MS);
					} catch (InterruptedException excepcion) {
						return;
					}
				}
			}
		}, "video-intro");
		hiloVideo.setDaemon(true);
		hiloVideo.start();
	}

	private void continuar() {
		if (!videoFinalizado) {
			finalizarVideo();
			repaint();
		} else {
			controlador_vistas.accionar_mostrar_menu();
		}
	}

	private void actualizar() {
		if (!reproduciendo) {
			return;
		}
		if (!videoFinalizado) {
			long transcurridoMs = (System.nanoTime() - inicioNs) / 1_000_000;
			if (transcurridoMs >= DURACION_VIDEO_MS) {
				finalizarVideo();
			} else {
				int cuadro = (int) Math.min(CANTIDAD_CUADROS - 1,
					transcurridoMs * CUADROS_POR_SEGUNDO / 1000);
				avanzarHasta(cuadro);
			}
		}
		repaint();
	}

	private void avanzarHasta(int cuadroObjetivo) {
		try {
			while (ultimoCuadroLeido < cuadroObjetivo) {
				ZipEntry entrada = fotogramas.getNextEntry();
				if (entrada == null) {
					finalizarVideo();
					return;
				}
				byte[] datos = leerEntrada(fotogramas);
				if (ultimoCuadroLeido + 1 == cuadroObjetivo) {
					cuadroActual = ImageIO.read(new ByteArrayInputStream(datos));
					if (cuadroActual == null) {
						throw new IOException("Fotograma invalido: " + entrada.getName());
					}
				}
				fotogramas.closeEntry();
				ultimoCuadroLeido++;
			}
		} catch (IOException e) {
			throw new IllegalStateException("No se pudo reproducir la introduccion", e);
		}
	}

	// ZipInputStream no tiene readAllBytes() en Java 8.
	private byte[] leerEntrada(ZipInputStream entrada) throws IOException {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		byte[] bloque = new byte[8192];
		int leidos = entrada.read(bloque);
		while (leidos != -1) {
			buffer.write(bloque, 0, leidos);
			leidos = entrada.read(bloque);
		}
		return buffer.toByteArray();
	}

	private void finalizarVideo() {
		videoFinalizado = true;
		if (audio != null) {
			audio.stop();
			audio.close();
			audio = null;
		}
		if (fotogramas != null) {
			try {
				fotogramas.close();
			} catch (IOException e) {
				throw new IllegalStateException("No se pudo cerrar la introduccion", e);
			}
			fotogramas = null;
		}
	}

	@Override
	protected void paintComponent(Graphics graficos) {
		super.paintComponent(graficos);
		Graphics2D g = (Graphics2D) graficos.create();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
			RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		BufferedImage imagen = videoFinalizado ? titulo : cuadroActual;
		if (imagen != null) {
			g.drawImage(imagen, X_VIDEO, Y_VIDEO, ANCHO_VIDEO, ALTO_VIDEO, null);
		}
		if (videoFinalizado) {
			if ((System.currentTimeMillis() / 450) % 2 == 0) {
				dibujarTexto(g, "PRESIONA ENTER O HAZ CLIC");
			}
		} else {
			dibujarTexto(g, "ENTER PARA OMITIR");
		}
		g.dispose();
	}

	private void dibujarTexto(Graphics2D g, String texto) {
		g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 18));
		FontMetrics medidas = g.getFontMetrics();
		int x = (ANCHO - medidas.stringWidth(texto)) / 2;
		g.setColor(Color.WHITE);
		g.drawString(texto, x, ALTO - 9);
	}

	private BufferedImage cargarImagen(String ruta) {
		URL recurso = getClass().getClassLoader().getResource(ruta);
		if (recurso == null) {
			throw new IllegalStateException("No se encontro la imagen: " + ruta);
		}
		try {
			BufferedImage imagen = ImageIO.read(recurso);
			if (imagen == null) {
				throw new IOException("Formato de imagen invalido");
			}
			return imagen;
		} catch (IOException e) {
			throw new IllegalStateException("No se pudo leer la imagen: " + ruta, e);
		}
	}

	private ZipInputStream abrirFotogramas() {
		InputStream recurso = getClass().getClassLoader().getResourceAsStream(CARPETA_RECURSOS + "fotogramas.zip");
		if (recurso == null) {
			throw new IllegalStateException("No se encontraron los fotogramas de la introduccion");
		}
		return new ZipInputStream(new BufferedInputStream(recurso));
	}

	private Clip abrirAudio() {
		URL recurso = getClass().getClassLoader().getResource(CARPETA_RECURSOS + "audio.wav");
		if (recurso == null) {
			throw new IllegalStateException("No se encontro el audio de la introduccion");
		}
		try (AudioInputStream flujo = AudioSystem.getAudioInputStream(recurso)) {
			Clip clip = AudioSystem.getClip();
			clip.open(flujo);
			return clip;
		} catch (IOException | UnsupportedAudioFileException | LineUnavailableException e) {
			System.err.println("No se pudo reproducir el audio de la introduccion: " + e.getMessage());
			return null;
		}
	}
}
