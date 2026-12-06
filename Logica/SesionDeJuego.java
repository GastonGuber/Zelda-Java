package Logica;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import Datos.Nivel.CargarNivel;
import Datos.Nivel.GeneradorNivel;
import GUI.Controladores.ControladorGrafica;
import Logica.Colisiones.CollisionManager;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Logica.Entidades.Enemigos.JefeDeNivel.JefeDeNivel;
import Logica.ModosDeJuego.ModoJuego;

public class SesionDeJuego {

	private static final int COLUMNA_SPAWN_LINK = 7;
	private static final int FILA_SPAWN_LINK = 4;
	private static final String RUTA_NIVEL_1 = "Datos/EspecificacionNiveles/nivel1.txt";
	private static final String RUTA_NIVEL_2 = "Datos/EspecificacionNiveles/nivel2.txt";

	private ModoJuego modo;
	private List<Nivel> niveles;
	private Nivel nivelActual;
	private CollisionManager collisionManager;
	private HiloActualizadorEntidades hiloEntidades;
	private HiloReloj hiloTiempo;
	private volatile boolean enEjecucion;
	private volatile boolean partidaFinalizada;
	private volatile boolean enTransicion;
	private volatile boolean enGameOver;
	private int segundosTranscurridos;

	private FabricaEntidades fabricaEntidades;
	private Mapa mapa;
	private Escena escenaActual;
	private Escena escenaInicial;
	private JefeDeNivel jefeFinal;
	private Link link;
	private ControladorGrafica controladorGrafica;
	private List<Entidad> entidadesRegistradas = new ArrayList<Entidad>();

	public SesionDeJuego(ModoJuego modo, FabricaEntidades fabricaEntidades) {
		this.modo = modo;
		this.fabricaEntidades = fabricaEntidades;
		niveles = new LinkedList<Nivel>();
		niveles.add(new Nivel("NIVEL 1", RUTA_NIVEL_1, Nivel.getTemaBase()));
		niveles.add(new Nivel("NIVEL 2", RUTA_NIVEL_2, Nivel.getTemaBase()));
		collisionManager = new CollisionManager();
	}

	public void iniciar() {
		if (enEjecucion) {
			return;
		}
		partidaFinalizada = false;
		if (nivelActual == null) {
			nivelActual = niveles.get(0);
		}
		escenaActual = cargarNivel(nivelActual);
		escenaInicial = escenaActual;
		entidadesRegistradas.clear();
		link = fabricaEntidades.crearLink(escenaActual.getPuntoSpawnX(), escenaActual.getPuntoSpawnY());
		if (jefeFinal != null) {
			jefeFinal.setObjetivo(link);
		}
		
		link.setAlRecibirDanio(new Runnable() {
			public void run() {
				modo.notificarDanio();
			}
		});
		escenaActual.agregarLink(link);
		controladorGrafica.cambiar_tema_escena(nivelActual.getTema());
		registrarEscenaEnGrafica();
		link.agregarObserver(controladorGrafica.registrar_link(link));
		modo.reiniciarEstadoNivel();
		modo.iniciar();
		segundosTranscurridos = 0;
		enEjecucion = true;
		controladorGrafica.mostrar_nivel(nivelActual.getNombre());
		controladorGrafica.mostrar_tiempo(segundosTranscurridos, modo.getTiempoRestante());
		iniciarHilos();
	}

	public void setControladorGrafica(ControladorGrafica controladorGrafica) {
		this.controladorGrafica = controladorGrafica;
	}

	private void registrarEscenaEnGrafica() {
		for (Entidad entidad : escenaActual.getEntidades()) {
			if (entidad != link && !entidad.estaDestruido()
					&& !entidadesRegistradas.contains(entidad)) {
				entidadesRegistradas.add(entidad);
				entidad.agregarObserver(controladorGrafica.registrar_entidad(entidad));
			}
		}
	}

	private void verificarCambioDeEscena() {
		int tamanio = Escena.getTamanioCelda();
		if (link.getX() <= 0) {
			cambiarEscena(mapa.getEscenaVecina(0, -1), escenaActual.getLimiteX() - tamanio, link.getY(), -1, 0);
		} else if (link.getX() >= escenaActual.getLimiteX()) {
			cambiarEscena(mapa.getEscenaVecina(0, 1), tamanio, link.getY(), 1, 0);
		} else if (link.getY() <= 0) {
			cambiarEscena(mapa.getEscenaVecina(-1, 0), link.getX(), escenaActual.getLimiteY() - tamanio, 0, -1);
		} else if (link.getY() >= escenaActual.getLimiteY()) {
			cambiarEscena(mapa.getEscenaVecina(1, 0), link.getX(), tamanio, 0, 1);
		}
	}

	private void cambiarEscena(Escena nuevaEscena, int xLink, int yLink, int direccionX, int direccionY) {
		if (nuevaEscena == null) {
			return;
		}
		enTransicion = true;
		controladorGrafica.preparar_transicion_escena();
		for (Entidad entidad : escenaActual.getEntidades()) {
			if (entidad != link) {
				entidad.quitarObservers();
			}
		}
		escenaActual.quitarEntidad(link);
		escenaActual = nuevaEscena;
		entidadesRegistradas.clear();
		mapa.setEscenaActual(nuevaEscena);
		escenaActual.agregarLink(link);
		if (nuevaEscena == escenaInicial) {
			link.establecerPuntoReaparicion(escenaInicial.getPuntoSpawnX(), escenaInicial.getPuntoSpawnY());
		} else {
			link.establecerPuntoReaparicion(xLink, yLink);
		}
		link.ubicar(xLink, yLink);
		controladorGrafica.limpiar_escena();
		registrarEscenaEnGrafica();
		controladorGrafica.desplazar_escena(direccionX, direccionY, new Runnable() {
			public void run() {
				enTransicion = false;
			}
		});
	}

	private void mostrarGameOver() {
		enGameOver = true;
		controladorGrafica.mostrar_game_over(new Runnable() {
			public void run() {
				reintentarNivel();
			}
		}, new Runnable() {
			public void run() {
				detenerHilos();
			}
		});
	}

	public void reintentarNivel() {
		if (!enGameOver) {
			return;
		}
		for (Entidad entidad : escenaActual.getEntidades()) {
			if (entidad != link) {
				entidad.quitarObservers();
			}
		}
		escenaActual.quitarEntidad(link);
		escenaActual = cargarNivel(nivelActual);
		escenaInicial = escenaActual;
		entidadesRegistradas.clear();
		escenaActual.agregarLink(link);
		link.establecerPuntoReaparicion(escenaActual.getPuntoSpawnX(), escenaActual.getPuntoSpawnY());
		link.ubicar(escenaActual.getPuntoSpawnX(), escenaActual.getPuntoSpawnY());
		if (jefeFinal != null) {
			jefeFinal.setObjetivo(link);
		}
		modo.iniciar();
		controladorGrafica.mostrar_tiempo(segundosTranscurridos, modo.getTiempoRestante());
		controladorGrafica.limpiar_escena();
		registrarEscenaEnGrafica();
		enGameOver = false;
	}

	private Escena cargarNivel(Nivel nivel) {
		jefeFinal = null;
		fabricaEntidades.setTema(nivel.getTema());
		try {
			GeneradorNivel generador = new GeneradorNivel(fabricaEntidades);
			mapa = generador.generar_mapa(nivel.getRutaArchivo());
			jefeFinal = generador.getJefeFinal();
			return mapa.getEscenaActual();
		} catch (RuntimeException excepcion) {
			System.err.println("No se pudo cargar el nivel, se usa una escena vacia: " + excepcion.getMessage());
			mapa = new Mapa();
			int x = COLUMNA_SPAWN_LINK * Escena.getTamanioCelda();
			int y = FILA_SPAWN_LINK * Escena.getTamanioCelda();
			Escena escenaVacia = new Escena((CargarNivel.getColumnas() - 1) * Escena.getTamanioCelda(),
					(CargarNivel.getFilas() - 1) * Escena.getTamanioCelda(), x, y);
			escenaVacia.setFabricaEntidades(fabricaEntidades);
			mapa.agregarEscena(escenaVacia);
			return escenaVacia;
		}
	}

	private boolean haySiguienteNivel() {
		return niveles.indexOf(nivelActual) + 1 < niveles.size();
	}

	private void pasarAlSiguienteNivel() {
		Nivel siguiente = niveles.get(niveles.indexOf(nivelActual) + 1);
		enTransicion = true;
		controladorGrafica.preparar_cambio_nivel(siguiente.getNombre());
		for (Entidad entidad : escenaActual.getEntidades()) {
			if (entidad != link) {
				entidad.quitarObservers();
			}
		}
		escenaActual.quitarEntidad(link);
		nivelActual = siguiente;
		escenaActual = cargarNivel(siguiente);
		escenaInicial = escenaActual;
		entidadesRegistradas.clear();
		escenaActual.agregarLink(link);
		link.establecerPuntoReaparicion(escenaActual.getPuntoSpawnX(), escenaActual.getPuntoSpawnY());
		link.ubicar(escenaActual.getPuntoSpawnX(), escenaActual.getPuntoSpawnY());
		if (jefeFinal != null) {
			jefeFinal.setObjetivo(link);
		}
		modo.iniciar();
		controladorGrafica.mostrar_tiempo(segundosTranscurridos, modo.getTiempoRestante());
		controladorGrafica.mostrar_nivel(siguiente.getNombre());
		controladorGrafica.limpiar_escena();
		controladorGrafica.cambiar_tema_escena(siguiente.getTema());
		registrarEscenaEnGrafica();
		controladorGrafica.finalizar_cambio_nivel(new Runnable() {
			public void run() {
				enTransicion = false;
			}
		});
	}

	public ModoJuego getModoJuego() {
		return modo;
	}

	public List<Nivel> getNiveles() {
		return niveles;
	}

	public Nivel getNivelActual() {
		return nivelActual;
	}

	public void iniciarHilos() {
		if (!enEjecucion || (hiloEntidades != null && hiloEntidades.isAlive())) {
			return;
		}
		hiloEntidades = new HiloActualizadorEntidades(this);
		hiloTiempo = new HiloReloj(this);
		hiloEntidades.iniciar();
		hiloTiempo.iniciar();
	}

	public void detenerHilos() {
		enEjecucion = false;
		if (hiloEntidades != null) {
			hiloEntidades.detener();
		}
		if (hiloTiempo != null) {
			hiloTiempo.detener();
		}
	}

	public void actualizarEntidades() {
		if (!enEjecucion || enTransicion || enGameOver) {
			return;
		}
		link.actualizar();
		for (Entidad entidad : escenaActual.getEntidades()) {
			if (entidad != link) {
				entidad.actualizar();
			}
		}
		collisionManager.procesarColisiones(escenaActual);
		if (link.consumirVueltaAlInicio()) {
			mostrarGameOver();
			return;
		}
		registrarEscenaEnGrafica();
		escenaActual.quitarDestruidas();
		if (!modo.partidaTerminada() && jefeFinal != null && jefeFinal.estaDestruido()) {
			if (haySiguienteNivel()) {
				pasarAlSiguienteNivel();
				return;
			}
			modo.marcarNivelCompletado();
		}
		verificarFinDePartida();
		if (!partidaFinalizada) {
			verificarCambioDeEscena();
		}
	}

	public void descontarSegundo() {
		modo.actualizar();
	}

	private synchronized void verificarFinDePartida() {
		if (partidaFinalizada || !modo.partidaTerminada()) {
			return;
		}
		partidaFinalizada = true;
		detenerHilos();
		controladorGrafica.mostrar_fin_partida(modo, link.getPuntaje());
	}

	public boolean estaEnEjecucion() {
		return enEjecucion;
	}

	public void ticTiempo() {
		if (!enEjecucion || enGameOver) {
			return;
		}
		descontarSegundo();
		segundosTranscurridos++;
		controladorGrafica.mostrar_tiempo(segundosTranscurridos, modo.getTiempoRestante());
		verificarFinDePartida();
	}

	public Link getLink() {
		return link;
	}

	public Escena getEscenaActual() {
		return escenaActual;
	}
}
