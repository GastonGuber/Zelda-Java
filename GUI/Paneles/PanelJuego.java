package GUI.Paneles;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Insets;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

import Datos.Recursos;
import GUI.ObserverGrafico;
import GUI.Controladores.ControladorVistas;
import GUI.Sprites.FabricaSprites;
import GUI.Sprites.Sprite;
import Logica.Observer;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;

/**
 * Pantalla del juego: arriba la escena con las entidades y abajo el panel de
 * informacion (estilo Link's Awakening) que observa a Link y muestra sus vidas,
 * puntaje, rupias y corazones.
 */
public class PanelJuego extends Panel implements Observer {

	private static final long serialVersionUID = 1L;
	private static final Color COLOR_PASTO = new Color(140, 200, 100);
	private static final Color COLOR_FONDO_INFORMACION = new Color(248, 248, 168);

	private static final int TAMANIO_ICONO = TAMANIO_CELDA / 2;
	private static final int ANCHO_RECUADRO = 28;
	private static final int ALTO_RECUADRO = 2 * ANCHO_RECUADRO;
	private static final int MARGEN_VERTICAL = 4;
	private static final int ALTO_INFORMACION = ALTO_RECUADRO + 2 * MARGEN_VERTICAL;
	private static final int MARGEN = TAMANIO_ICONO;
	private static final int FILA_SUPERIOR = (ALTO_INFORMACION - 2 * TAMANIO_ICONO) / 2;
	private static final int FILA_INFERIOR = FILA_SUPERIOR + TAMANIO_ICONO;
	private static final int X_RECUADRO_1 = MARGEN;
	private static final int X_RECUADRO_2 = X_RECUADRO_1 + 4 * ANCHO_RECUADRO;
	private static final int X_VIDAS = X_RECUADRO_2 + 4 * ANCHO_RECUADRO;
	private static final int X_PUNTAJE = X_VIDAS + 2 * TAMANIO_ICONO;
	private static final int X_RUPIAS = X_PUNTAJE + 7 * TAMANIO_ICONO;
	private static final int CORAZONES_POR_FILA = 7;
	private static final int MAXIMO_CORAZONES = 14;
	private static final int X_CORAZONES = ANCHO - MARGEN - CORAZONES_POR_FILA * TAMANIO_ICONO;
	private static final int DIGITOS_VIDAS = 1;
	private static final int DIGITOS_RUPIAS = 3;
	private static final int DIGITOS_PUNTAJE = 5;
	private static final int DURACION_TRANSICION_MS = 200;
	private static final long PERIODO_TRANSICION_MS = 16L;
	private static final int DURACION_CARTEL_NIVEL_MS = 1500;
	private static final Font FUENTE_CARTEL_NIVEL = new Font("Monospaced", Font.BOLD, 40);

	protected JPanel panel_escena;
	protected JLabel fondo_escena;
	protected JLabel grafico_link;
	protected JLabel label_tiempo;
	protected Sprite sprite_fondo;
	protected JPanel panel_informacion;
	protected Sprite sprite_hud;
	protected Map<Integer, Icon> iconos_hud;
	protected JLabel[] labels_vidas;
	protected JLabel[] labels_puntaje;
	protected JLabel[] labels_rupias;
	protected JLabel[] labels_corazones;
	protected JLabel label_escudo;
	protected JLabel label_espada;
	protected Sprite sprite_escudo;
	protected Sprite sprite_espada;
	private static final Border BORDE_EQUIPADO = BorderFactory.createLineBorder(Color.YELLOW, 2);
	private static final Border BORDE_ESCUDO_ACTIVO = BorderFactory.createLineBorder(Color.GREEN, 2);
	protected Link link;
	private BufferedImage escenaAnterior;
	private JComponent capaTransicion;
	// Hilo que anima la transicion entre escenas y el cartel de nivel (sin Timer).
	private Thread hiloTransicion;
	private Icon icono_espada;
	private String nombre_nivel = "";
	private int segundos_transcurridos;
	private int segundos_restantes = -1;

	// Pantalla de Game Over (tapa toda la ventana cuando Link se queda sin vidas). Se arma
	// con JLabel y JButton, con el mismo fondo, tipografia y botones que el menu principal.
	private static final String RUTA_FONDO_GAME_OVER = "imagenes/menu/fondo_menu.gif";
	private static final int CUADROS_MUERTE = 6;
	private static final int MS_CUADRO_MUERTE = 130;
	private static final int VUELTAS_MUERTE = 3;
	private static final int LADO_LINK_GAME_OVER = 96;
	private static final Color DORADO = new Color(255, 215, 0);
	private static final Color ROJO_GAME_OVER = new Color(216, 40, 40);
	private static final Color FONDO_BOTON = new Color(20, 20, 20);
	private JPanel capaGameOver;
	private JLabel lbl_link_muerte;
	private JButton[] botones_game_over;
	private ImageIcon[] cuadros_muerte;
	// Sprite de Link del dominio elegido: de ahi salen los cuadros de la animacion de muerte.
	protected Sprite sprite_link;
	private Thread hiloGameOver;
	private int opcion_game_over;
	private Runnable accion_reintentar;
	private Runnable accion_menu;

	public PanelJuego(ControladorVistas controlador_vistas, Sprite sprite_hud, Sprite sprite_fondo, Sprite sprite_espada, Sprite sprite_escudo, Sprite sprite_link) {

		super(controlador_vistas);

		this.sprite_hud = sprite_hud;
		this.sprite_fondo = sprite_fondo;
		this.sprite_espada = sprite_espada;
		this.sprite_escudo = sprite_escudo;
		this.sprite_link = sprite_link;

		iconos_hud = new HashMap<Integer, Icon>();

		setPreferredSize(new Dimension(ANCHO, ALTO + ALTO_INFORMACION));
		setLayout(new BorderLayout());
		setFocusable(true);
		setFocusTraversalKeysEnabled(false);

		agregar_panel_escena();
		agregar_panel_informacion();
	}

	public Observer incorporar_entidad(Entidad entidad) {
		ObserverGrafico observer_grafico = new ObserverGrafico(entidad);
		agregar_grafico(observer_grafico);
		return observer_grafico;
	}

	public Observer incorporar_link(Link link) {
		ObserverGrafico observer_link = new ObserverGrafico(link);
		agregar_grafico(observer_link);
		grafico_link = observer_link;
		this.link = link;
		link.agregarObserver(this);
		actualizar();
		return observer_link;
	}

	// Saca de la escena los graficos de todas las entidades menos el de Link,
	// para mostrar las de la escena nueva cuando Link cambia de escena.
	public void limpiar_entidades() {
		for (Component componente : panel_escena.getComponents()) {
			if (componente != fondo_escena && componente != grafico_link
					&& componente != label_tiempo && componente != capaTransicion) {
				panel_escena.remove(componente);
			}
		}
		panel_escena.repaint();
	}

	// Conserva una imagen de la habitacion saliente antes de reemplazar sus entidades.
	public void preparar_transicion_escena() {
		cancelar_transicion();
		escenaAnterior = capturar_escena();
		final BufferedImage imagen = escenaAnterior;
		capaTransicion = new JComponent() {
			private static final long serialVersionUID = 1L;
			@Override
			protected void paintComponent(Graphics graficos) {
				graficos.drawImage(imagen, 0, 0, null);
			}
		};
		mostrar_capa_transicion();
	}

	public void desplazar_escena(final int direccionX, final int direccionY, final Runnable alTerminar) {
		if (escenaAnterior == null) {
			alTerminar.run();
			return;
		}
		final BufferedImage saliente = escenaAnterior;
		capaTransicion.setVisible(false);
		boolean linkVisible= grafico_link != null && grafico_link.isVisible();
		if(grafico_link!=null){
			grafico_link.setVisible(false);
		}
		final BufferedImage entrante = capturar_escena();
		if(grafico_link!=null){
			grafico_link.setVisible(linkVisible);
		}
		panel_escena.remove(capaTransicion);
		capaTransicion = null;
		escenaAnterior = null;
		final long inicio = System.nanoTime();
		capaTransicion = new JComponent() {
			private static final long serialVersionUID = 1L;
			@Override
			protected void paintComponent(Graphics graficos) {
				double avance = Math.min(1.0,
						(System.nanoTime() - inicio) / (DURACION_TRANSICION_MS * 1_000_000.0));
				int desplazamientoX = (int) Math.round(avance * ANCHO);
				int desplazamientoY = (int) Math.round(avance * ALTO);
				graficos.drawImage(saliente, -direccionX * desplazamientoX, -direccionY * desplazamientoY, null);
				graficos.drawImage(entrante, direccionX * (ANCHO - desplazamientoX),
						direccionY * (ALTO - desplazamientoY), null);
			}
		};
		mostrar_capa_transicion();
		final JComponent capa = capaTransicion;
		iniciar_hilo_transicion(new Runnable() {
			public void run() {
				try {
					while (System.nanoTime() - inicio < DURACION_TRANSICION_MS * 1_000_000L) {
						SwingUtilities.invokeLater(new Runnable() {
							public void run() {
								capa.repaint();
							}
						});
						Thread.sleep(PERIODO_TRANSICION_MS);
					}
				} catch (InterruptedException excepcion) {
					return;
				}
				terminar_transicion(alTerminar);
			}
		});
		panel_escena.repaint();
	}

	// Tapa la escena con el nombre del nivel mientras se cargan sus entidades.
	public void mostrar_cartel_nivel(final String nombreNivel) {
		cancelar_transicion();
		capaTransicion = new JComponent() {
			private static final long serialVersionUID = 1L;
			@Override
			protected void paintComponent(Graphics graficos) {
				graficos.setColor(Color.BLACK);
				graficos.fillRect(0, 0, getWidth(), getHeight());
				graficos.setFont(FUENTE_CARTEL_NIVEL);
				graficos.setColor(new Color(255, 215, 0));
				int anchoTexto = graficos.getFontMetrics().stringWidth(nombreNivel);
				int altoTexto = graficos.getFontMetrics().getAscent();
				graficos.drawString(nombreNivel, (getWidth() - anchoTexto) / 2, (getHeight() + altoTexto) / 2);
			}
		};
		mostrar_capa_transicion();
	}

	public void ocultar_cartel_nivel(final Runnable alTerminar) {
		if (capaTransicion == null) {
			alTerminar.run();
			return;
		}
		iniciar_hilo_transicion(new Runnable() {
			public void run() {
				try {
					Thread.sleep(DURACION_CARTEL_NIVEL_MS);
				} catch (InterruptedException excepcion) {
					return;
				}
				terminar_transicion(alTerminar);
			}
		});
	}

	private void iniciar_hilo_transicion(Runnable animacion) {
		hiloTransicion = new Thread(animacion, "transicion-escena");
		hiloTransicion.setDaemon(true);
		hiloTransicion.start();
	}

	// Al terminar la animacion, vuelve al hilo de Swing para quitar la capa y avisar.
	private void terminar_transicion(final Runnable alTerminar) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				cancelar_transicion();
				alTerminar.run();
			}
		});
	}

	public void cambiar_fondo(Sprite sprite_fondo) {
		this.sprite_fondo = sprite_fondo;
		fondo_escena.setIcon(cargar_icono(sprite_fondo.getRutaImagenActual(), ANCHO, ALTO));
		panel_escena.repaint();
	}

	private void mostrar_capa_transicion() {
		capaTransicion.setBounds(0, 0, ANCHO, ALTO);
		panel_escena.add(capaTransicion);
		panel_escena.setComponentZOrder(capaTransicion, label_tiempo.isVisible() ? 1 : 0);
		if (label_tiempo.isVisible()) {
			panel_escena.setComponentZOrder(label_tiempo, 0);
		}
		panel_escena.repaint();
	}

	private BufferedImage capturar_escena() {
		boolean tiempoVisible = label_tiempo.isVisible();
		label_tiempo.setVisible(false);
		BufferedImage captura = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
		Graphics2D graficos = captura.createGraphics();
		panel_escena.paint(graficos);
		graficos.dispose();
		label_tiempo.setVisible(tiempoVisible);
		return captura;
	}

	private void cancelar_transicion() {
		if (hiloTransicion != null) {
			if (hiloTransicion != Thread.currentThread()) {
				hiloTransicion.interrupt();
			}
			hiloTransicion = null;
		}
		if (capaTransicion != null) {
			panel_escena.remove(capaTransicion);
			capaTransicion = null;
			panel_escena.repaint();
		}
		escenaAnterior = null;
	}

	// Game Over: titulo, Link con la animacion de muerte y dos botones (reintentar / menu).
	// Se elige con el mouse o con las flechas y ENTER.
	public void mostrar_game_over(Runnable reintentar, Runnable volverAlMenu) {
		ocultar_game_over();
		accion_reintentar = reintentar;
		accion_menu = volverAlMenu;
		cargar_cuadros_muerte();

		final Image fondo = Recursos.icono(RUTA_FONDO_GAME_OVER).getImage();
		capaGameOver = new JPanel(new BorderLayout()) {
			private static final long serialVersionUID = 1L;
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				g.drawImage(fondo, 0, 0, getWidth(), getHeight(), this);
				g.setColor(new Color(0, 0, 0, 190));
				g.fillRect(0, 0, getWidth(), getHeight());
			}
		};
		capaGameOver.setBackground(Color.BLACK);
		capaGameOver.add(crear_contenido_game_over(), BorderLayout.CENTER);

		// Se oculta el HUD y la capa tapa toda la ventana.
		panel_informacion.setVisible(false);
		capaGameOver.setBounds(0, 0, ANCHO, ALTO + ALTO_INFORMACION);
		panel_escena.add(capaGameOver);
		panel_escena.setComponentZOrder(capaGameOver, 0);
		elegir_opcion_game_over(0);
		iniciar_animacion_muerte();
		revalidate();
		repaint();
	}

	private JPanel crear_contenido_game_over() {
		JPanel contenido = new JPanel(new GridBagLayout());
		contenido.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.insets = new Insets(6, 0, 6, 0);

		JLabel lblTitulo = new JLabel("GAME OVER", JLabel.CENTER);
		lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 72));
		lblTitulo.setForeground(ROJO_GAME_OVER);
		gbc.gridy = 0; contenido.add(lblTitulo, gbc);

		JLabel lblMensaje = new JLabel("Te quedaste sin vidas - " + nombre_nivel.toUpperCase(), JLabel.CENTER);
		lblMensaje.setFont(new Font("Monospaced", Font.BOLD, 16));
		lblMensaje.setForeground(Color.WHITE);
		lblMensaje.setOpaque(true);
		lblMensaje.setBackground(FONDO_BOTON);
		lblMensaje.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
		gbc.gridy = 1; contenido.add(lblMensaje, gbc);

		lbl_link_muerte = new JLabel(cuadros_muerte[0]);
		lbl_link_muerte.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
		gbc.gridy = 2; contenido.add(lbl_link_muerte, gbc);

		JPanel panelBotones = new JPanel(new GridLayout(1, 2, 16, 0));
		panelBotones.setOpaque(false);
		botones_game_over = new JButton[2];
		botones_game_over[0] = crear_boton_game_over("Reintentar");
		botones_game_over[1] = crear_boton_game_over("Menú principal");
		for (int i = 0; i < botones_game_over.length; i++) {
			final int opcion = i;
			botones_game_over[i].addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					opcion_game_over = opcion;
					confirmar_game_over();
				}
			});
			panelBotones.add(botones_game_over[i]);
		}
		gbc.gridy = 3; contenido.add(panelBotones, gbc);
		return contenido;
	}

	// Mismo boton que el menu principal: fondo oscuro, letra blanca y borde dorado.
	private JButton crear_boton_game_over(String texto) {
		JButton boton = new JButton(texto);
		boton.setFont(new Font("Monospaced", Font.BOLD, 18));
		boton.setPreferredSize(new Dimension(220, 42));
		boton.setFocusable(false);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setRolloverEnabled(false);
		boton.setBackground(FONDO_BOTON);
		boton.setForeground(Color.WHITE);
		boton.setBorder(BorderFactory.createLineBorder(DORADO, 2));
		return boton;
	}

	// El boton elegido con las flechas se pinta de dorado.
	private void elegir_opcion_game_over(int opcion) {
		opcion_game_over = opcion;
		for (int i = 0; i < botones_game_over.length; i++) {
			boolean elegido = i == opcion;
			botones_game_over[i].setBackground(elegido ? DORADO : FONDO_BOTON);
			botones_game_over[i].setForeground(elegido ? Color.BLACK : Color.WHITE);
		}
	}

	private void cargar_cuadros_muerte() {
		if (cuadros_muerte != null) {
			return;
		}
		cuadros_muerte = new ImageIcon[CUADROS_MUERTE];
		for (int i = 0; i < CUADROS_MUERTE; i++) {
			BufferedImage cuadro = cargar_imagen(sprite_link.getRutaImagen(Link.getSpriteMuerte() + i));
			cuadros_muerte[i] = new ImageIcon(cuadro.getScaledInstance(LADO_LINK_GAME_OVER, LADO_LINK_GAME_OVER, Image.SCALE_REPLICATE));
		}
	}

	// Hilo de la animacion: Link gira unas vueltas y queda tirado en el piso.
	private void iniciar_animacion_muerte() {
		detener_animacion_muerte();
		final Thread hilo = new Thread(new Runnable() {
			public void run() {
				int giros = VUELTAS_MUERTE * (CUADROS_MUERTE - 2);
				for (int paso = 0; paso <= giros && hiloGameOver == Thread.currentThread(); paso++) {
					final int cuadro = paso < giros ? 1 + paso % (CUADROS_MUERTE - 2) : CUADROS_MUERTE - 1;
					SwingUtilities.invokeLater(new Runnable() {
						public void run() {
							if (lbl_link_muerte != null) {
								lbl_link_muerte.setIcon(cuadros_muerte[cuadro]);
							}
						}
					});
					try {
						Thread.sleep(MS_CUADRO_MUERTE);
					} catch (InterruptedException excepcion) {
						return;
					}
				}
			}
		}, "animacion-game-over");
		hilo.setDaemon(true);
		hiloGameOver = hilo;
		hilo.start();
	}

	private void detener_animacion_muerte() {
		Thread hilo = hiloGameOver;
		hiloGameOver = null;
		if (hilo != null) {
			hilo.interrupt();
		}
	}

	public void ocultar_game_over() {
		if (capaGameOver != null) {
			detener_animacion_muerte();
			panel_escena.remove(capaGameOver);
			capaGameOver = null;
			lbl_link_muerte = null;
			panel_informacion.setVisible(true);
			revalidate();
			repaint();
		}
	}

	public boolean hay_game_over() {
		return capaGameOver != null;
	}

	public void mover_seleccion_game_over(int desplazamiento) {
		elegir_opcion_game_over((opcion_game_over + desplazamiento + 2) % 2);
	}

	public void confirmar_game_over() {
		Runnable accion = opcion_game_over == 0 ? accion_reintentar : accion_menu;
		ocultar_game_over();
		accion.run();
	}

	private BufferedImage cargar_imagen(String ruta) {
		URL recurso = getClass().getClassLoader().getResource(ruta);
		if (recurso == null) {
			throw new IllegalStateException("No se encontro la imagen: " + ruta);
		}
		try {
			return ImageIO.read(recurso);
		} catch (IOException e) {
			throw new IllegalStateException("No se pudo cargar la imagen: " + ruta, e);
		}
	}

	// Deja la pantalla lista para empezar una partida nueva.
	public void reiniciar() {
		cancelar_transicion();
		ocultar_game_over();
		for (Component componente : panel_escena.getComponents()) {
			if (componente != fondo_escena && componente != label_tiempo) {
				panel_escena.remove(componente);
			}
		}
		grafico_link = null;
		link = null;
		label_tiempo.setVisible(false);
		segundos_transcurridos = 0;
		segundos_restantes = -1;
		panel_escena.repaint();
	}

	// Muestra el nivel actual y el tiempo transcurrido (y lo que queda, en Contrarreloj).
	public void mostrar_nivel(String nombreNivel) {
		nombre_nivel = nombreNivel;
		actualizar_label_tiempo();
	}

	public void mostrar_tiempo(int segundosTranscurridos, int segundosRestantes) {
		segundos_transcurridos = segundosTranscurridos;
		segundos_restantes = segundosRestantes;
		actualizar_label_tiempo();
	}

	private void actualizar_label_tiempo() {
		String texto = nombre_nivel + "  TIEMPO " + formato_tiempo(segundos_transcurridos);
		if (segundos_restantes >= 0) {
			texto += "  RESTA " + formato_tiempo(segundos_restantes);
		}
		label_tiempo.setText(texto);
		label_tiempo.setVisible(true);
		panel_escena.setComponentZOrder(label_tiempo, 0);
	}

	private String formato_tiempo(int segundos) {
		return String.format("%02d:%02d", segundos / 60, segundos % 60);
	}

	public void agregar_grafico(JLabel grafico) {
		// Link siempre queda arriba de las demas entidades: lo nuevo se agrega justo
		// debajo de el (antes se agregaba en la posicion 1, y con el cartel de tiempo
		// visible eso dejaba las entidades nuevas encima de Link).
		int posicion = 0;
		if (grafico_link != null && grafico_link.getParent() == panel_escena) {
			posicion = panel_escena.getComponentZOrder(grafico_link) + 1;
		}
		panel_escena.add(grafico, posicion);
		if (capaTransicion != null) {
			panel_escena.setComponentZOrder(capaTransicion, label_tiempo.isVisible() ? 1 : 0);
		}
		panel_escena.setComponentZOrder(label_tiempo, 0);
		panel_escena.repaint();
	}

	public void quitar_grafico(JLabel grafico) {
		panel_escena.remove(grafico);
		panel_escena.repaint();
	}

	// De interfaz Observer: Link avisa que cambio su estado

	public void actualizar() {
		actualizar_info_link(link);
	}

	protected void actualizar_info_link(Link link) {
		mostrar_numero(labels_vidas, link.getVidas());
		mostrar_numero(labels_puntaje, link.getPuntaje());
		mostrar_numero(labels_rupias, link.getRupias());
		mostrar_corazones(link.getCorazones(), link.getVidaMaxima());
		actualizar_objetos_equipados(link);
	}

	protected void mostrar_numero(JLabel[] labels_digitos, int numero) {
		int valor = Math.min(Math.max(numero, 0), maximo_con_digitos(labels_digitos.length));
		for (int i = labels_digitos.length - 1; i >= 0; i--) {
			labels_digitos[i].setIcon(obtener_icono(FabricaSprites.getHudDigito0() + valor % 10));
			valor = valor / 10;
		}
	}

	protected int maximo_con_digitos(int cantidad_digitos) {
		int maximo = 1;
		for (int i = 0; i < cantidad_digitos; i++) {
			maximo = maximo * 10;
		}
		return maximo - 1;
	}

	protected void mostrar_corazones(float corazones, float vida_maxima) {
		for (int i = 0; i < labels_corazones.length; i++) {
			if (i < vida_maxima) {
				labels_corazones[i].setIcon(obtener_icono(estado_corazon(corazones - i)));
			} else {
				labels_corazones[i].setIcon(null);
			}
		}
	}

	protected int estado_corazon(float restante) {
		int estado;
		if (restante >= 1) {
			estado = FabricaSprites.getHudCorazonLleno();
		} else if (restante >= 0.5f) {
			estado = FabricaSprites.getHudCorazonMedio();
		} else {
			estado = FabricaSprites.getHudCorazonVacio();
		}
		return estado;
	}

	// Operaciones propias para construccion de PanelJuego

	protected void agregar_panel_escena() {
		panel_escena = new JPanel(null);
		panel_escena.setPreferredSize(new Dimension(ANCHO, ALTO));
		panel_escena.setBackground(COLOR_PASTO);
		fondo_escena = new JLabel(cargar_icono(sprite_fondo.getRutaImagenActual(), ANCHO, ALTO));
		fondo_escena.setBounds(0, 0, ANCHO, ALTO);
		panel_escena.add(fondo_escena);

		label_tiempo = new JLabel("", JLabel.CENTER);
		label_tiempo.setFont(new Font("Monospaced", Font.BOLD, 16));
		label_tiempo.setForeground(new Color(255, 215, 0));
		label_tiempo.setBackground(new Color(0, 0, 0));
		label_tiempo.setOpaque(true);
		label_tiempo.setBounds(ANCHO - 410, 8, 400, 28);
		label_tiempo.setVisible(false);
		panel_escena.add(label_tiempo);
		panel_escena.setComponentZOrder(label_tiempo, 0);

		add(panel_escena, BorderLayout.CENTER);
	}

	protected void agregar_panel_informacion() {
		panel_informacion = new JPanel(null);
		panel_informacion.setPreferredSize(new Dimension(ANCHO, ALTO_INFORMACION));
		panel_informacion.setBackground(COLOR_FONDO_INFORMACION);
		agregar_recuadro_objeto(X_RECUADRO_1);
		agregar_recuadro_objeto(X_RECUADRO_2);
		agregar_iconos_objetos();
		agregar_seccion_vidas();
		agregar_seccion_puntaje();
		agregar_seccion_rupias();
		agregar_seccion_corazones();
		add(panel_informacion, BorderLayout.SOUTH);
	}

	protected void agregar_iconos_objetos() {

		int y = MARGEN_VERTICAL + (ALTO_RECUADRO - TAMANIO_ICONO) / 2;

		int x_escudo = X_RECUADRO_1 + (3 * ANCHO_RECUADRO - TAMANIO_ICONO) / 2;
		int x_espada = X_RECUADRO_2 + (3 * ANCHO_RECUADRO - TAMANIO_ICONO) / 2;

		label_escudo = new JLabel();
		label_escudo.setBounds(x_escudo, y, TAMANIO_ICONO, TAMANIO_ICONO);
		label_escudo.setIcon(cargar_icono(sprite_escudo.getRutaImagenActual(), TAMANIO_ICONO, TAMANIO_ICONO));

		label_espada = new JLabel();
		label_espada.setBounds(x_espada, y, TAMANIO_ICONO, TAMANIO_ICONO);
		label_espada.setVisible(false);
		icono_espada = cargar_icono(sprite_espada.getRutaImagenActual(), TAMANIO_ICONO, TAMANIO_ICONO);

		panel_informacion.add(label_escudo);
		panel_informacion.add(label_espada);
	}

	protected void actualizar_objetos_equipados(Link link) {

		boolean tieneEspada = link.getEspada() != null;

		label_espada.setVisible(tieneEspada);

		// El icono se carga una sola vez (antes se leia del disco en cada paso de Link).
		if (tieneEspada && label_espada.getIcon() != icono_espada) {
			label_espada.setIcon(icono_espada);
		}

		boolean escudoEquipado =
				link.getObjetoEquipado() == link.getEscudo();

		boolean espadaEquipada =
				tieneEspada && link.getObjetoEquipado() == link.getEspada();

		label_escudo.setBorder(
				link.tieneEscudoActivo() ? BORDE_ESCUDO_ACTIVO
						: escudoEquipado ? BORDE_EQUIPADO : null
		);

		label_espada.setBorder(
				espadaEquipada ? BORDE_EQUIPADO : null
		);

		panel_informacion.repaint();
	}

	protected void agregar_recuadro_objeto(int x) {
		agregar_corchete(FabricaSprites.getHudCorcheteAbierto(), x);
		agregar_corchete(FabricaSprites.getHudCorcheteCerrado(), x + 2 * ANCHO_RECUADRO);
	}

	protected void agregar_corchete(int estado, int x) {
		JLabel label = new JLabel(obtener_icono(estado, ANCHO_RECUADRO, ALTO_RECUADRO));
		label.setBounds(x, MARGEN_VERTICAL, ANCHO_RECUADRO, ALTO_RECUADRO);
		panel_informacion.add(label);
	}

	protected void agregar_seccion_vidas() {
		agregar_label_informacion(X_VIDAS, FILA_SUPERIOR).setIcon(obtener_icono(FabricaSprites.getHudVida()));
		labels_vidas = agregar_digitos(DIGITOS_VIDAS, X_VIDAS, FILA_INFERIOR);
	}

	protected void agregar_seccion_puntaje() {
		labels_puntaje = agregar_digitos(DIGITOS_PUNTAJE, X_PUNTAJE, FILA_INFERIOR);
	}

	protected void agregar_seccion_rupias() {
		agregar_label_informacion(X_RUPIAS, FILA_SUPERIOR).setIcon(obtener_icono(FabricaSprites.getHudRupia()));
		labels_rupias = agregar_digitos(DIGITOS_RUPIAS, X_RUPIAS, FILA_INFERIOR);
	}

	protected void agregar_seccion_corazones() {
		labels_corazones = new JLabel[MAXIMO_CORAZONES];
		for (int i = 0; i < MAXIMO_CORAZONES; i++) {
			int x = X_CORAZONES + (i % CORAZONES_POR_FILA) * TAMANIO_ICONO;
			int y = FILA_SUPERIOR + (i / CORAZONES_POR_FILA) * TAMANIO_ICONO;
			labels_corazones[i] = agregar_label_informacion(x, y);
		}
	}

	protected JLabel[] agregar_digitos(int cantidad, int x, int y) {
		JLabel[] labels = new JLabel[cantidad];
		for (int i = 0; i < cantidad; i++) {
			labels[i] = agregar_label_informacion(x + i * TAMANIO_ICONO, y);
		}
		mostrar_numero(labels, 0);
		return labels;
	}

	protected JLabel agregar_label_informacion(int x, int y) {
		JLabel label = new JLabel();
		label.setBounds(x, y, TAMANIO_ICONO, TAMANIO_ICONO);
		panel_informacion.add(label);
		return label;
	}

	protected Icon obtener_icono(int estado) {
		return obtener_icono(estado, TAMANIO_ICONO, TAMANIO_ICONO);
	}

	protected Icon obtener_icono(int estado, int ancho, int alto) {
		Icon icono = iconos_hud.get(estado);
		if (icono == null) {
			icono = cargar_icono(sprite_hud.getRutaImagen(estado), ancho, alto);
			iconos_hud.put(estado, icono);
		}
		return icono;
	}

	protected Icon cargar_icono(String ruta, int ancho, int alto) {
		URL recurso = getClass().getClassLoader().getResource(ruta);
		if (recurso == null) {
			throw new IllegalStateException("No se encontro la imagen: " + ruta);
		}
		try {
			return new ImageIcon(escalar(ImageIO.read(recurso), ancho, alto));
		} catch (IOException e) {
			throw new IllegalStateException("No se pudo cargar la imagen: " + ruta, e);
		}
	}

	protected BufferedImage escalar(BufferedImage imagen, int ancho, int alto) {
		BufferedImage resultado = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graficos = resultado.createGraphics();
		graficos.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		graficos.drawImage(imagen, 0, 0, ancho, alto, null);
		graficos.dispose();
		return resultado;
	}
}
