package GUI.Sprites;

import java.awt.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.Map;

import GUI.Dominios.DominioGrafico;
import GUI.Paneles.Panel;
import Logica.Entidades.Link;

public class FabricaSprites {

	private static final int ESTADO_INICIAL = 0;
	// Imagenes de 32x32: por 3 queda de 96 px, el doble que Link (como en el juego original).
	private static final int ESCALA_STONE_HINOX = 3;
	private static final Color FONDO_TRANSPARENTE_LINK = new Color(0, 128, 0);

	private static final String TEMA_BASE = "";
	// Mismo orden que Link.indiceDireccion().
	private static final String[] DIRECCIONES_LINK = {"derecha", "izquierda", "arriba", "abajo"};

	private static final int HUD_CORAZON_LLENO = 0;
	private static final int HUD_CORAZON_MEDIO = 1;
	private static final int HUD_CORAZON_VACIO = 2;
	private static final int HUD_RUPIA = 3;
	private static final int HUD_VIDA = 4;
	private static final int HUD_CORCHETE_ABIERTO = 5;
	private static final int HUD_CORCHETE_CERRADO = 6;
	private static final int HUD_DIGITO_0 = 10;

	protected DominioGrafico dominio;
	protected String tema;

	public FabricaSprites(DominioGrafico dominio) {
		this.dominio = dominio;
		this.tema = TEMA_BASE;
	}

	// El tema solo cambia el escenario: fondo, paredes, rocas, pasto, agua y caidas.
	// Sus imagenes van en una subcarpeta del dominio con la misma estructura.
	public void setTema(String tema) {
		this.tema = tema;
	}

	public String getTema() {
		return tema;
	}

	public Sprite crearSpriteLink() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		imagenes.put(ESTADO_INICIAL, rutaEntidad("link", "derecha1.png"));
		imagenes.put(Link.getSpriteGolpeado(), rutaEntidad("link", "golpeado.png"));
		for (int d = 0; d < DIRECCIONES_LINK.length; d++) {
			String direccion = DIRECCIONES_LINK[d];
			for (int paso = 0; paso < 2; paso++) {
				String numero = String.valueOf(paso + 1);
				imagenes.put(Link.getSpriteCaminar() + d * 2 + paso, rutaEntidad("link", direccion + numero + ".png"));
				imagenes.put(Link.getSpritePasto() + d * 2 + paso, rutaEntidad("link", "pasto_" + direccion + numero + ".png"));
				imagenes.put(Link.getSpriteEscudo() + d * 2 + paso, rutaEntidad("link", "escudo_" + direccion + numero + ".png"));
				imagenes.put(Link.getSpriteEspada() + d * 2 + paso, rutaEntidad("link", "espada_" + direccion + numero + ".png"));
			}
			imagenes.put(Link.getSpriteEscudoAlzado() + d, rutaEntidad("link", "escudo_alzado_" + direccion + ".png"));
			for (int fotograma = 0; fotograma < 4; fotograma++) {
				imagenes.put(Link.getSpriteCargando() + d * 4 + fotograma,
						rutaEntidad("link", "cargando_" + direccion + "_" + (fotograma + 1) + ".png"));
			}
		}
		for (int fotograma = 0; fotograma < 8; fotograma++) {
			imagenes.put(Link.getSpriteGiro() + fotograma, rutaEntidad("link", "giro_" + (fotograma + 1) + ".png"));
			imagenes.put(Link.getSpriteGiroIzquierda() + fotograma,
					rutaEntidad("link", "giro_izquierda_" + (fotograma + 1) + ".png"));
		}
		for (int fotograma = 0; fotograma < 3; fotograma++) {
			imagenes.put(Link.getSpriteCaida() + fotograma, rutaEntidad("link", "caida_" + (fotograma + 1) + ".png"));
		}
		for (int fotograma = 0; fotograma < 6; fotograma++) {
			imagenes.put(Link.getSpriteMuerte() + fotograma, rutaEntidad("link", "muerte_" + (fotograma + 1) + ".png"));
		}
		Sprite sprite = new Sprite(imagenes, ESTADO_INICIAL, Panel.getTamanioCelda() / 16,
				FONDO_TRANSPARENTE_LINK);
		sprite.setDesplazamientos(desplazamientosLink());
		return sprite;
	}

	// Donde esta el cuerpo de Link (16x16) dentro de las imagenes con espada.
	private Map<Integer, Point> desplazamientosLink() {
		Map<Integer, Point> desplazamientos = new HashMap<Integer, Point>();
		desplazamientos.put(Link.getSpriteCargando() + 8, new Point(0, 11));
		desplazamientos.put(Link.getSpriteCargando() + 9, new Point(0, 11));
		desplazamientos.put(Link.getSpriteCargando() + 10, new Point(0, 11));
		desplazamientos.put(Link.getSpriteCargando() + 11, new Point(0, 11));
		desplazamientos.put(Link.getSpriteCargando() + 0, new Point(1, 0));
		desplazamientos.put(Link.getSpriteCargando() + 1, new Point(1, 0));
		desplazamientos.put(Link.getSpriteCargando() + 2, new Point(1, 0));
		desplazamientos.put(Link.getSpriteCargando() + 3, new Point(1, 0));
		desplazamientos.put(Link.getSpriteCargando() + 4, new Point(9, 0));
		desplazamientos.put(Link.getSpriteCargando() + 5, new Point(10, 0));
		desplazamientos.put(Link.getSpriteCargando() + 6, new Point(9, 0));
		desplazamientos.put(Link.getSpriteCargando() + 7, new Point(10, 0));
		desplazamientos.put(Link.getSpriteEspada() + 6, new Point(11, 0));
		desplazamientos.put(Link.getSpriteEspada() + 4, new Point(12, 13));
		desplazamientos.put(Link.getSpriteEspada() + 5, new Point(0, 16));
		desplazamientos.put(Link.getSpriteEspada() + 0, new Point(2, 13));
		desplazamientos.put(Link.getSpriteEspada() + 1, new Point(2, 8));
		desplazamientos.put(Link.getSpriteEspada() + 2, new Point(12, 13));
		desplazamientos.put(Link.getSpriteEspada() + 3, new Point(15, 0));
		desplazamientos.put(Link.getSpriteGiro() + 0, new Point(1, 0));
		desplazamientos.put(Link.getSpriteGiro() + 1, new Point(1, 0));
		desplazamientos.put(Link.getSpriteGiro() + 2, new Point(1, 13));
		desplazamientos.put(Link.getSpriteGiro() + 3, new Point(0, 16));
		desplazamientos.put(Link.getSpriteGiro() + 4, new Point(10, 13));
		desplazamientos.put(Link.getSpriteGiro() + 5, new Point(15, 0));
		desplazamientos.put(Link.getSpriteGiro() + 6, new Point(12, 1));
		desplazamientos.put(Link.getSpriteGiroIzquierda() + 0, new Point(11, 0));
		desplazamientos.put(Link.getSpriteGiroIzquierda() + 1, new Point(15, 0));
		desplazamientos.put(Link.getSpriteGiroIzquierda() + 2, new Point(12, 13));
		desplazamientos.put(Link.getSpriteGiroIzquierda() + 3, new Point(0, 16));
		desplazamientos.put(Link.getSpriteGiroIzquierda() + 4, new Point(2, 13));
		desplazamientos.put(Link.getSpriteGiroIzquierda() + 5, new Point(1, 0));
		desplazamientos.put(Link.getSpriteGiroIzquierda() + 6, new Point(1, 1));
		return desplazamientos;
	}

	public Sprite crearSpriteHud() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		imagenes.put(HUD_CORAZON_LLENO, rutaHud("corazon_lleno.png"));
		imagenes.put(HUD_CORAZON_MEDIO, rutaHud("corazon_medio.png"));
		imagenes.put(HUD_CORAZON_VACIO, rutaHud("corazon_vacio.png"));
		imagenes.put(HUD_RUPIA, rutaHud("rupia.png"));
		imagenes.put(HUD_VIDA, rutaHud("vida.png"));
		imagenes.put(HUD_CORCHETE_ABIERTO, rutaHud("corchete_abierto.png"));
		imagenes.put(HUD_CORCHETE_CERRADO, rutaHud("corchete.png"));
		for (int digito = 0; digito <= 9; digito++) {
			imagenes.put(HUD_DIGITO_0 + digito, rutaHud(digito + ".png"));
		}
		return new Sprite(imagenes, HUD_CORAZON_LLENO);
	}

	// Moblin y Octorok: 0 abajo, 1 arriba, 2 y 3 de costado (mirando a la izquierda;
	// para la derecha se espeja la imagen).
	public Sprite crearSpriteMoblin() {
		return crearSpriteCuatroCuadros("moblin");
	}

	public Sprite crearSpriteOctorok() {
		return crearSpriteCuatroCuadros("octorok");
	}

	private Sprite crearSpriteCuatroCuadros(String entidad) {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		for (int i = 0; i < 4; i++) {
			imagenes.put(i, rutaEntidad(entidad, entidad + "_" + (i + 1) + ".png"));
		}
		return new Sprite(imagenes, ESTADO_INICIAL, Panel.getTamanioCelda() / 16, null);
	}

	// Moblin con espada y escudo: 0-1 caminando, 2-3 embestida a la izquierda,
	// 4-5 a la derecha, 6-7 hacia arriba (hacia abajo usa los de caminar).
	public Sprite crearSpriteMoblinConEspadaYEscudo() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		String carpeta = "moblin_espada_escudo";
		imagenes.put(0, rutaEntidad(carpeta, "caminar_1.png"));
		imagenes.put(1, rutaEntidad(carpeta, "caminar_2.png"));
		imagenes.put(2, rutaEntidad(carpeta, "embestida_izquierda_1.png"));
		imagenes.put(3, rutaEntidad(carpeta, "embestida_izquierda_2.png"));
		imagenes.put(4, rutaEntidad(carpeta, "embestida_derecha_1.png"));
		imagenes.put(5, rutaEntidad(carpeta, "embestida_derecha_2.png"));
		imagenes.put(6, rutaEntidad(carpeta, "embestida_arriba_1.png"));
		imagenes.put(7, rutaEntidad(carpeta, "embestida_arriba_2.png"));
		Sprite sprite = new Sprite(imagenes, ESTADO_INICIAL, Panel.getTamanioCelda() / 16, null);
		Map<Integer, Point> desplazamientos = new HashMap<Integer, Point>();
		desplazamientos.put(0, new Point(2, 0));
		desplazamientos.put(1, new Point(2, 0));
		desplazamientos.put(2, new Point(8, 0));
		desplazamientos.put(3, new Point(14, 0));
		desplazamientos.put(6, new Point(0, 14));
		desplazamientos.put(7, new Point(0, 8));
		sprite.setDesplazamientos(desplazamientos);
		return sprite;
	}

	public Sprite crearSpriteProyectilOctorok() {
		return centrarProyectil(crearSpriteEntidad("octorok", "proyectil_octorok.png"));
	}

	// La imagen del proyectil es de 16x16 con el dibujo en el medio; el area de golpe es
	// la parte central, asi que la imagen se corre 4 pixeles (12 en pantalla).
	private Sprite centrarProyectil(Sprite sprite) {
		Map<Integer, Point> desplazamientos = new HashMap<Integer, Point>();
		desplazamientos.put(ESTADO_INICIAL, new Point(4, 4));
		sprite.setDesplazamientos(desplazamientos);
		return sprite;
	}

	// El rayo del Wizzrobe tiene un dibujo distinto para cada direccion.
	public Sprite crearSpriteProyectilWizzrobe(int direccionX, int direccionY) {
		String direccion;
		if (direccionX < 0) {
			direccion = "izquierda";
		} else if (direccionX > 0) {
			direccion = "derecha";
		} else if (direccionY < 0) {
			direccion = "arriba";
		} else {
			direccion = "abajo";
		}
		return centrarProyectil(crearSpriteEntidad("wizzrobe", "proyectil_" + direccion + ".png"));
	}

	public Sprite crearSpriteErizoDeMar() {
		return crearSpriteEntidad("erizo_de_mar", "erizo_de_mar.png");
	}

	public Sprite crearSpriteTrampaDeCuchillas() {
		return crearSpriteEntidad("trampa_de_cuchillas", "trampa_de_cuchillas.png");
	}

	// Wizzrobe: 0 de frente, 1 de espaldas, 2 de costado (mirando a la izquierda) y
	// 3 apareciendo (solo el sombrero).
	public Sprite crearSpriteWizzrobe() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		imagenes.put(0, rutaEntidad("wizzrobe", "wizzrobe_1.png"));
		imagenes.put(1, rutaEntidad("wizzrobe", "wizzrobe_2.png"));
		imagenes.put(2, rutaEntidad("wizzrobe", "wizzrobe_3.png"));
		imagenes.put(3, rutaEntidad("wizzrobe", "wizzrobe_aparecer.png"));
		return new Sprite(imagenes, ESTADO_INICIAL, Panel.getTamanioCelda() / 16, null);
	}

	public Sprite crearSpriteMasterStalfos() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		// 0-2: caminar; 3-9 y 10-13: dos ataques de espada.
		for (int i = 0; i < 3; i++) {
			imagenes.put(i, rutaEntidad("master_stalfos", "master_stalfos_" + (i + 1) + ".png"));
		}
		for (int i = 4; i <= 14; i++) {
			imagenes.put(i - 1, rutaEntidad("master_stalfos", "master_stalfos_" + i + ".png"));
		}
		imagenes.put(14, rutaEntidad("master_stalfos", "master_stalfos_golpeado.png"));
		for (int i = 1; i <= 5; i++) {
			imagenes.put(14 + i, rutaEntidad("master_stalfos", "master_stalfos_piezas_" + i + ".png"));
		}
		return new Sprite(imagenes, ESTADO_INICIAL, 2, null);
	}

	public Sprite crearSpriteStoneHinox() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		// Estados definidos en StoneHinox.
		imagenes.put(0, rutaEntidad("stone_hinox", "stone_hinox_caminar.png"));
		imagenes.put(1, rutaEntidad("stone_hinox", "stone_hinox_embestida.png"));
		imagenes.put(2, rutaEntidad("stone_hinox", "stone_hinox_vulnerable.png"));
		imagenes.put(3, rutaEntidad("stone_hinox", "stone_hinox_lanzar_rocas.png"));
		imagenes.put(4, rutaEntidad("stone_hinox", "stone_hinox_golpe_piso.png"));
		imagenes.put(5, rutaEntidad("stone_hinox", "stone_hinox_golpeado.png"));
		return new Sprite(imagenes, ESTADO_INICIAL, ESCALA_STONE_HINOX, null);
	}

	public Sprite crearSpriteRocaLanzada() {
		// La imagen ya mide el tamanio en el que se dibuja, por eso no se escala.
		return new Sprite(mapeoDeUnaRuta(rutaEntidad("stone_hinox", "roca_lanzada.png")), ESTADO_INICIAL);
	}

	public Sprite crearSpriteRoca() {
		return crearSpriteEscenario("roca", "roca.png");
	}

	public Sprite crearSpriteAgua() {
		return crearSpriteEscenario("agua", "agua.png");
	}

	public Sprite crearSpritePasto() {
		return crearSpriteEscenario("pasto", "pasto.png");
	}

	public Sprite crearSpriteSueloQuebradizo() {
		return crearSpriteEscenario("suelo_quebradizo", "suelo_quebradizo.png");
	}

	public Sprite crearSpriteCaidaAlVacio() {
		return crearSpriteEscenario("caida_al_vacio", "caida_al_vacio.png");
	}

	public Sprite crearSpriteRupia() {
		return crearSpriteEntidad("rupia", "rupia.png");
	}

	public Sprite crearSpriteCorazon() {
		return crearSpriteEntidad("corazon", "corazon.png");
	}

	public Sprite crearSpriteFragmentoCorazon() {
		return crearSpriteEntidad("fragmento_corazon", "fragmento_corazon.png");
	}

	public Sprite crearSpriteBellota() {
		return crearSpriteEntidad("bellota", "bellota.png");
	}

	public Sprite crearSpritePared(String tipo) {
		return crearSpriteEscenario("pared", "pared_" + tipo + ".png");
	}

	public Sprite crearSpriteFondoEscena() {
		return new Sprite(mapeoDeUnaRuta(rutaCarpetaTema() + "/escenas/habitacion.png"), ESTADO_INICIAL);
	}

	protected Sprite crearSpriteEntidad(String entidad, String nombreImagen) {
		return new Sprite(mapeoDeUnaRuta(rutaEntidad(entidad, nombreImagen)), ESTADO_INICIAL,
				Panel.getTamanioCelda() / 16, null);
	}

	protected Sprite crearSpriteEscenario(String entidad, String nombreImagen) {
		return new Sprite(mapeoDeUnaRuta(rutaEscenario(entidad, nombreImagen)), ESTADO_INICIAL,
				Panel.getTamanioCelda() / 16, null);
	}

	protected String rutaCarpetaTema() {
		if (tema.isEmpty()) {
			return dominio.getRutaCarpeta();
		}
		return dominio.getRutaCarpeta() + "/" + tema;
	}

	protected String rutaEscenario(String entidad, String nombreImagen) {
		return rutaCarpetaTema() + "/entidades/" + entidad + "/" + nombreImagen;
	}

	protected String rutaHud(String nombreImagen) {
		return dominio.getRutaCarpeta() + "/hud/" + nombreImagen;
	}

	protected String rutaEntidad(String entidad, String nombreImagen) {
		return dominio.getRutaCarpeta() + "/entidades/" + entidad + "/" + nombreImagen;
	}

	protected Map<Integer, String> mapeoDeUnaRuta(String ruta) {
		Map<Integer, String> mapeo = new HashMap<Integer, String>();
		mapeo.put(ESTADO_INICIAL, ruta);
		return mapeo;
	}

	public Sprite crearSpriteEspada() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		imagenes.put(ESTADO_INICIAL, rutaEntidad("espada", "espada.png"));
		return new Sprite(imagenes, ESTADO_INICIAL, Panel.getTamanioCelda() / 16, null);
	}

	public Sprite crearSpriteEscudo() {
		Map<Integer, String> imagenes = new HashMap<Integer, String>();
		imagenes.put(ESTADO_INICIAL, rutaEntidad("escudo", "escudo.png"));
		return new Sprite(imagenes, ESTADO_INICIAL, Panel.getTamanioCelda() / 16, null);
	}

	// Estados del sprite del HUD que usa PanelJuego.
	public static int getHudCorazonLleno() {
		return HUD_CORAZON_LLENO;
	}

	public static int getHudCorazonMedio() {
		return HUD_CORAZON_MEDIO;
	}

	public static int getHudCorazonVacio() {
		return HUD_CORAZON_VACIO;
	}

	public static int getHudRupia() {
		return HUD_RUPIA;
	}

	public static int getHudVida() {
		return HUD_VIDA;
	}

	public static int getHudCorcheteAbierto() {
		return HUD_CORCHETE_ABIERTO;
	}

	public static int getHudCorcheteCerrado() {
		return HUD_CORCHETE_CERRADO;
	}

	public static int getHudDigito0() {
		return HUD_DIGITO_0;
	}
}
