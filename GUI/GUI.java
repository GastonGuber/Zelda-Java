package GUI;

import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import GUI.Controladores.ControladorGrafica;
import GUI.Controladores.ControladorJuego;
import GUI.Controladores.ControladorVistas;
import GUI.Dominios.DominioGrafico;
import GUI.Dominios.DominioOriginal;
import GUI.Paneles.PanelIntro;
import GUI.Paneles.PanelJuego;
import GUI.Paneles.PanelModoDeJuego;
import GUI.Paneles.PanelRanking;
import GUI.Paneles.MenuPrincipal;
import GUI.Sprites.FabricaSprites;
import Datos.Ranking.Ranking;
import Sonidos.GestorSonido;
import Logica.Observer;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Logica.ModosDeJuego.ModoJuego;

public class GUI implements ControladorVistas, ControladorGrafica {

	protected JFrame ventana;
	protected PanelIntro panel_intro;
	protected PanelJuego panel_juego;
	protected MenuPrincipal menu_principal;
	protected PanelModoDeJuego panel_modo_juego;
	protected PanelRanking panel_ranking;
	protected Ranking ranking;
	protected FabricaSprites fabrica_sprites;
	protected DominioGrafico dominio;
	protected Programa programa;
	private ControladorJuego controladorJuego;
	private final KeyEventDispatcher despachadorJuego = new KeyEventDispatcher() {
		public boolean dispatchKeyEvent(KeyEvent evento) {
			return despacharTeclaJuego(evento);
		}
	};
	private boolean despachadorRegistrado;

	public GUI() {
		panel_intro = new PanelIntro(this);
		menu_principal= new MenuPrincipal(this);
		panel_modo_juego = new PanelModoDeJuego(this);
		ranking = new Ranking();
		panel_ranking = new PanelRanking(this, ranking);
		dominio = new DominioOriginal();
		crear_panel_juego();
		configurar_ventana();
	}

	// El panel del juego toma el HUD, el fondo, la espada y el escudo del dominio elegido.
	private void crear_panel_juego() {
		fabrica_sprites = new FabricaSprites(dominio);
		panel_juego = new PanelJuego(this, fabrica_sprites.crearSpriteHud(), fabrica_sprites.crearSpriteFondoEscena(), fabrica_sprites.crearSpriteEspada(), fabrica_sprites.crearSpriteEscudo(), fabrica_sprites.crearSpriteLink());
	}

	public DominioGrafico get_dominio() {
		return dominio;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	@Override
	public void registrar_controlador_juego(ControladorJuego controladorJuego) {
		this.controladorJuego = controladorJuego;
		if (!despachadorRegistrado) {
			KeyboardFocusManager.getCurrentKeyboardFocusManager()
					.addKeyEventDispatcher(despachadorJuego);
			despachadorRegistrado = true;
		}
		panel_juego.requestFocusInWindow();
	}

	private boolean despacharTeclaJuego(KeyEvent evento) {
		if (!ventana.isActive()
				|| ventana.getContentPane() != panel_juego) {
			return false;
		}
		if (panel_juego.hay_game_over()) {
			return despacharTeclaGameOver(evento);
		}
		switch (evento.getKeyCode()) {
			case KeyEvent.VK_UP:
			case KeyEvent.VK_DOWN:
			case KeyEvent.VK_LEFT:
			case KeyEvent.VK_RIGHT:
			case KeyEvent.VK_A:
			case KeyEvent.VK_S:
			case KeyEvent.VK_TAB:
				break;
			default:
				return false;
		}
		if (evento.getID() == KeyEvent.KEY_PRESSED) {
			controladorJuego.keyPressed(evento);
		} else if (evento.getID() == KeyEvent.KEY_RELEASED) {
			controladorJuego.keyReleased(evento);
		} else {
			return false;
		}
		return true;
	}

	// Con el Game Over en pantalla, las flechas eligen el boton y ENTER (o A) lo confirma.
	private boolean despacharTeclaGameOver(KeyEvent evento) {
		if (evento.getID() != KeyEvent.KEY_PRESSED) {
			return true;
		}
		switch (evento.getKeyCode()) {
			case KeyEvent.VK_LEFT:
			case KeyEvent.VK_UP:
				panel_juego.mover_seleccion_game_over(-1);
				return true;
			case KeyEvent.VK_RIGHT:
			case KeyEvent.VK_DOWN:
				panel_juego.mover_seleccion_game_over(1);
				return true;
			case KeyEvent.VK_ENTER:
			case KeyEvent.VK_SPACE:
			case KeyEvent.VK_A:
				panel_juego.confirmar_game_over();
				return true;
			default:
				return false;
		}
	}

	protected void configurar_ventana() {
		ventana = new JFrame("Zelda - Comision 13");
		ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		ventana.setResizable(false);
		ventana.setContentPane(panel_intro);
		ventana.pack();
		ventana.setLocationRelativeTo(null);
		ventana.setVisible(true);
	}

	// De interfaz ControladorVistas

	public void accionar_elegir_dominio(DominioGrafico dominio) {
		this.dominio = dominio;
		GestorSonido.setCarpetaDominio(dominio.getCarpetaSonidos());
		crear_panel_juego();
	}

	public void accionar_iniciar_partida(ModoJuego modo) {
		panel_intro.detener();
		programa.iniciarPartida(modo);
	}

	public void accionar_mostrar_menu() {
        panel_intro.detener();
        ventana.setContentPane(menu_principal);
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        refrescar();
        menu_principal.requestFocusInWindow();
    }

    public void accionar_mostrar_ranking() {
        panel_ranking.actualizar();
        mostrar_panel_ranking();
    }

    private void mostrar_panel_ranking() {
        ventana.setContentPane(panel_ranking);
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        refrescar();
        panel_ranking.requestFocusInWindow();
    }

    public void accionar_mostrar_seleccion() {
        panel_modo_juego.mostrar_eleccion_dominio();
        ventana.setContentPane(panel_modo_juego);
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        refrescar();
        panel_modo_juego.requestFocusInWindow();
    }

    public void accionar_salir() {
        System.exit(0);
    }

	// De interfaz ControladorGrafica

	public void mostrar_pantalla_juego() {
		ventana.setContentPane(panel_juego);
		ventana.pack();
		ventana.setLocationRelativeTo(null);
		refrescar();
		panel_juego.requestFocusInWindow();
	}

	public Observer registrar_entidad(final Entidad entidad) {
		// El observer se crea en el hilo de Swing; el arreglo sirve para devolverlo desde la clase anonima.
		final Observer[] resultado = new Observer[1];
		ejecutarEnEDT(new Runnable() {
			public void run() {
				resultado[0] = panel_juego.incorporar_entidad(entidad);
				refrescar();
			}
		});
		return resultado[0];
	}

	public Observer registrar_link(Link link) {
		Observer observer = panel_juego.incorporar_link(link);
		refrescar();
		return observer;
	}

	public void limpiar_escena() {
		ejecutarEnEDT(new Runnable() {
			public void run() {
				panel_juego.limpiar_entidades();
				refrescar();
			}
		});
	}

	public void preparar_transicion_escena() {
		ejecutarEnEDT(new Runnable() {
			public void run() {
				panel_juego.preparar_transicion_escena();
			}
		});
	}

	public void desplazar_escena(final int direccionX, final int direccionY, final Runnable alTerminar) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				panel_juego.desplazar_escena(direccionX, direccionY, alTerminar);
			}
		});
	}

	public void preparar_cambio_nivel(final String nombreNivel) {
		ejecutarEnEDT(new Runnable() {
			public void run() {
				panel_juego.mostrar_cartel_nivel(nombreNivel);
			}
		});
	}

	public void cambiar_tema_escena(final String tema) {
		ejecutarEnEDT(new Runnable() {
			public void run() {
				fabrica_sprites.setTema(tema);
				panel_juego.cambiar_fondo(fabrica_sprites.crearSpriteFondoEscena());
				refrescar();
			}
		});
	}

	public void finalizar_cambio_nivel(final Runnable alTerminar) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				panel_juego.ocultar_cartel_nivel(alTerminar);
			}
		});
	}

	private void ejecutarEnEDT(Runnable accion) {
		if (SwingUtilities.isEventDispatchThread()) {
			accion.run();
			return;
		}
		try {
			SwingUtilities.invokeAndWait(accion);
		} catch (Exception excepcion) {
			throw new IllegalStateException("No se pudo actualizar la escena", excepcion);
		}
	}

	public void reiniciar_pantalla_juego() {
		panel_juego.reiniciar();
	}

	public void mostrar_nivel(final String nombreNivel) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				panel_juego.mostrar_nivel(nombreNivel);
			}
		});
	}

	public void mostrar_tiempo(final int segundosTranscurridos, final int segundosRestantes) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				panel_juego.mostrar_tiempo(segundosTranscurridos, segundosRestantes);
			}
		});
	}

	// Al terminar la partida se muestra la pantalla del ranking con el resultado; si el
	// puntaje entra en el Top 5 del modo, ahi mismo se pide el nombre.
	public void mostrar_fin_partida(final ModoJuego modo, final int puntaje) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				String titulo = modo.esVictoria() ? "¡Victoria!" : "Partida terminada";
				panel_ranking.mostrar_fin_partida(titulo, modo.getMensajeFinPartida(), modo.getNombre(), puntaje);
				mostrar_panel_ranking();
			}
		});
	}

	public void mostrar_game_over(final Runnable reintentar, final Runnable salir) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				panel_juego.mostrar_game_over(reintentar, new Runnable() {
					public void run() {
						salir.run();
						accionar_mostrar_menu();
					}
				});
			}
		});
	}

	protected void refrescar() {
		ventana.revalidate();
		ventana.repaint();
	}


}
