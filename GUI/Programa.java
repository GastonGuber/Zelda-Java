
  package GUI;

import java.awt.EventQueue;
import java.util.LinkedList;
import java.util.List;

import GUI.Controladores.ControladorGrafica;
import GUI.Controladores.ControladorJuego;
import GUI.Controladores.ControladorLink;
import GUI.Controladores.ControladorVistas;
import GUI.Sprites.FabricaSprites;
import Logica.FabricaEntidades;
import Logica.Mapa;
import Logica.Observer;
import Logica.SesionDeJuego;
import Logica.Entidades.Link;
import Logica.ModosDeJuego.ModoJuego;

public class Programa {
	private SesionDeJuego partidaActiva;
	private List<Mapa> mapas;
	private ControladorJuego cJuego;
	private ControladorVistas cVistas;
	private ControladorGrafica cGrafica;
	private GUI gui;

	public Programa() {
		gui = new GUI();
		mapas = new LinkedList<Mapa>();
		cJuego = new ControladorLink();
		cVistas = gui;
		cGrafica = gui;
		gui.setPrograma(this);
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				new Programa();
			}
		});
	}

	public void agregarMapa(Mapa mapa) {
		mapas.add(mapa);
	}

	public void crearPartida(ModoJuego modo) {
		// Las entidades se dibujan con el dominio grafico que se eligio antes del modo.
		FabricaEntidades fabricaEntidades = new FabricaEntidades(new FabricaSprites(gui.get_dominio()));
		partidaActiva = new SesionDeJuego(
				modo, fabricaEntidades);
	}

	public void iniciarPartida(ModoJuego modo) {
		if (partidaActiva != null) {
			partidaActiva.detenerHilos();
		}
		crearPartida(modo);
		iniciarPartidaActiva();
	}

	public void finalizarPartida() {
		if (partidaActiva != null) {
			partidaActiva.detenerHilos();
		}
		partidaActiva = null;
	}

	public SesionDeJuego getSesionDeJuego() {
		return partidaActiva;
	}

	private void iniciarPartidaActiva() {
		cGrafica.reiniciar_pantalla_juego();
		partidaActiva.setControladorGrafica(cGrafica);
		partidaActiva.iniciar();
		Link link = partidaActiva.getLink();
		cJuego.controlar(link);
		cGrafica.registrar_controlador_juego(cJuego);
		cGrafica.mostrar_pantalla_juego();
	}

}
