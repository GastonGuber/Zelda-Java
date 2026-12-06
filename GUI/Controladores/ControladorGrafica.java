package GUI.Controladores;

import Logica.Observer;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Logica.ModosDeJuego.ModoJuego;

public interface ControladorGrafica {
	public void mostrar_pantalla_juego();
	public Observer registrar_entidad(Entidad entidad);
	public Observer registrar_link(Link link);
	public void registrar_controlador_juego(ControladorJuego controladorJuego);
	public void limpiar_escena();
	public void preparar_transicion_escena();
	public void desplazar_escena(int direccionX, int direccionY, Runnable alTerminar);
	public void preparar_cambio_nivel(String nombreNivel);
	public void cambiar_tema_escena(String tema);
	public void finalizar_cambio_nivel(Runnable alTerminar);
	public void reiniciar_pantalla_juego();
	public void mostrar_nivel(String nombreNivel);
	// Si segundosRestantes es negativo, el modo no tiene limite de tiempo.
	public void mostrar_tiempo(int segundosTranscurridos, int segundosRestantes);
	// Si el puntaje entra en el ranking del modo, pide el nombre y lo guarda.
	public void mostrar_fin_partida(ModoJuego modo, int puntaje);
	// Link se quedo sin vidas: muestra la pantalla de Game Over.
	public void mostrar_game_over(Runnable reintentar, Runnable salir);
}
