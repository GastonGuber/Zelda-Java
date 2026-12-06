package GUI.Controladores;

import GUI.Dominios.DominioGrafico;
import Logica.ModosDeJuego.ModoJuego;

public interface ControladorVistas {
	public void accionar_elegir_dominio(DominioGrafico dominio);
	public void accionar_iniciar_partida(ModoJuego modo);
	public void accionar_mostrar_ranking();
	public void accionar_mostrar_seleccion();
	public void accionar_mostrar_menu();
}
