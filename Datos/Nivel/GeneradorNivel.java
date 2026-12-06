package Datos.Nivel;

import Logica.Escena;
import Logica.FabricaEntidades;
import Logica.Mapa;
import Logica.Entidades.Entidad;
import Logica.Entidades.Enemigos.JefeDeNivel.JefeDeNivel;
import Logica.Entidades.Enemigos.JefeDeNivel.MasterStalfos;
import Logica.Entidades.Enemigos.JefeDeNivel.StoneHinox;

/**
 * Arma el Mapa del juego a partir de la matriz que devuelve CargarNivel:
 * cada simbolo del archivo se convierte en la entidad que le corresponde.
 */
public class GeneradorNivel {

	protected static final String SIMBOLOS_OBSTACULOS = "XAPVS";
	// Los fragmentos de corazon ('F') no se toman del archivo: se pone uno por escena
	// en una celda libre al azar, asi cada nivel tiene exactamente 4.
	protected static final String SIMBOLOS_POWER_UPS = "RBCG";
	protected static final char SUELO_LIBRE = '.';
	protected static final String SIMBOLOS_ENEMIGOS = "MEOZTWJH";
	protected static final char SPAWN_LINK = 'L';

	protected FabricaEntidades fabrica_entidades;
	private JefeDeNivel jefeFinal;

	public GeneradorNivel(FabricaEntidades fabrica_entidades) {
		this.fabrica_entidades = fabrica_entidades;
	}

	public JefeDeNivel getJefeFinal() {
		return jefeFinal;
	}

	public Mapa generar_mapa(String ruta_archivo) {
		jefeFinal = null;
		char[][][][] nivel = new CargarNivel().cargar_nivel(ruta_archivo);
		Mapa mapa = new Mapa();
		for (int fila = 0; fila < CargarNivel.getFilasNivel(); fila++) {
			for (int columna = 0; columna < CargarNivel.getColumnasNivel(); columna++) {
				mapa.agregarEscena(generar_escena(nivel[fila][columna]));
			}
		}
		return mapa;
	}

	protected Escena generar_escena(char[][] celdas) {
		int limite_x = (CargarNivel.getColumnas() - 1) * Escena.getTamanioCelda();
		int limite_y = (CargarNivel.getFilas() - 1) * Escena.getTamanioCelda();
		int spawn_x = (CargarNivel.getColumnas() / 2) * Escena.getTamanioCelda();
		int spawn_y = (CargarNivel.getFilas() / 2) * Escena.getTamanioCelda();
		for (int fila = 0; fila < CargarNivel.getFilas(); fila++) {
			for (int columna = 0; columna < CargarNivel.getColumnas(); columna++) {
				if (celdas[fila][columna] == SPAWN_LINK) {
					spawn_x = columna * Escena.getTamanioCelda();
					spawn_y = fila * Escena.getTamanioCelda();
				}
			}
		}
		Escena escena = new Escena(limite_x, limite_y, spawn_x, spawn_y);
		escena.setFabricaEntidades(fabrica_entidades);
		// Primero el piso y los obstaculos, despues los power-ups y por ultimo los
		// enemigos, para que se dibujen uno encima del otro en ese orden.
		agregar_entidades(escena, celdas, SIMBOLOS_OBSTACULOS);
		agregar_entidades(escena, celdas, SIMBOLOS_POWER_UPS);
		agregar_fragmento_corazon(escena, celdas);
		agregar_entidades(escena, celdas, SIMBOLOS_ENEMIGOS);
		return escena;
	}

	protected void agregar_entidades(Escena escena, char[][] celdas, String simbolos) {
		for (int fila = 0; fila < CargarNivel.getFilas(); fila++) {
			for (int columna = 0; columna < CargarNivel.getColumnas(); columna++) {
				char simbolo = celdas[fila][columna];
				if (simbolos.indexOf(simbolo) >= 0) {
					int x = columna * Escena.getTamanioCelda();
					int y = fila * Escena.getTamanioCelda();
					Entidad entidad;
					if (simbolo == 'X' && es_borde(fila, columna)) {
						entidad = fabrica_entidades.crearPared(x, y, tipo_pared(fila, columna));
					} else {
						entidad = crear_entidad(simbolo, x, y);
					}
					escena.agregarEntidad(entidad);
				}
			}
		}
	}

	// Elige al azar una celda libre del interior de la escena y pone ahi un fragmento de corazon.
	protected void agregar_fragmento_corazon(Escena escena, char[][] celdas) {
		int libres = 0;
		for (int fila = 1; fila < CargarNivel.getFilas() - 1; fila++) {
			for (int columna = 1; columna < CargarNivel.getColumnas() - 1; columna++) {
				if (celdas[fila][columna] == SUELO_LIBRE) {
					libres++;
				}
			}
		}
		if (libres == 0) {
			return;
		}
		int elegida = (int) (Math.random() * libres);
		for (int fila = 1; fila < CargarNivel.getFilas() - 1; fila++) {
			for (int columna = 1; columna < CargarNivel.getColumnas() - 1; columna++) {
				if (celdas[fila][columna] == SUELO_LIBRE) {
					if (elegida == 0) {
						escena.agregarEntidad(fabrica_entidades.crearFragmentoCorazon(
								columna * Escena.getTamanioCelda(), fila * Escena.getTamanioCelda()));
						return;
					}
					elegida--;
				}
			}
		}
	}

	protected boolean es_borde(int fila, int columna) {
		return fila == 0 || columna == 0 || fila == CargarNivel.getFilas() - 1 || columna == CargarNivel.getColumnas() - 1;
	}

	protected String tipo_pared(int fila, int columna) {
		String vertical = "";
		String horizontal = "";
		if (fila == 0) {
			vertical = "arriba";
		} else if (fila == CargarNivel.getFilas() - 1) {
			vertical = "abajo";
		}
		if (columna == 0) {
			horizontal = "izquierda";
		} else if (columna == CargarNivel.getColumnas() - 1) {
			horizontal = "derecha";
		}
		String tipo;
		if (vertical.isEmpty()) {
			tipo = horizontal;
		} else if (horizontal.isEmpty()) {
			tipo = vertical;
		} else {
			tipo = vertical + "_" + horizontal;
		}
		return tipo;
	}

	protected Entidad crear_entidad(char simbolo, int x, int y) {
		Entidad entidad;
		switch (simbolo) {
			case 'X': entidad = fabrica_entidades.crearRoca(x, y); break;
			case 'A': entidad = fabrica_entidades.crearAgua(x, y); break;
			case 'P': entidad = fabrica_entidades.crearPasto(x, y); break;
			case 'V': entidad = fabrica_entidades.crearCaidaAlVacio(x, y); break;
			case 'S': entidad = fabrica_entidades.crearSueloQuebradizo(x, y); break;
			case 'R': entidad = fabrica_entidades.crearRupia(x, y); break;
			case 'B': entidad = fabrica_entidades.crearBellota(x, y); break;
			case 'C': entidad = fabrica_entidades.crearCorazon(x, y); break;
			case 'F': entidad = fabrica_entidades.crearFragmentoCorazon(x, y); break;
			case 'G': entidad = fabrica_entidades.crearItemEspada(x, y); break;
			case 'M': entidad = fabrica_entidades.crearMoblin(x, y); break;
			case 'E': entidad = fabrica_entidades.crearMoblinConEspadaYEscudo(x, y); break;
			case 'O': entidad = fabrica_entidades.crearOctorok(x, y); break;
			case 'Z': entidad = fabrica_entidades.crearErizoDeMar(x, y); break;
			case 'T': entidad = fabrica_entidades.crearTrampaDeCuchillas(x, y); break;
			case 'W': entidad = fabrica_entidades.crearWizzrobe(x, y); break;
			case 'J':
				MasterStalfos masterStalfos = fabrica_entidades.crearMasterStalfos(x, y);
				jefeFinal = masterStalfos;
				entidad = masterStalfos;
				break;
			case 'H':
				StoneHinox stoneHinox = fabrica_entidades.crearStoneHinox(x, y);
				jefeFinal = stoneHinox;
				entidad = stoneHinox;
				break;
			default: entidad = null;
		}
		return entidad;
	}
}
