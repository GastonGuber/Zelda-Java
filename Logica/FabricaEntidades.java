package Logica;

import GUI.Sprites.FabricaSprites;
import GUI.Sprites.Sprite;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Logica.Entidades.Enemigos.EnemigoCaminante.Moblin;
import Logica.Entidades.Enemigos.EnemigoCaminante.MoblinConEspadaYEscudo;
import Logica.Entidades.Enemigos.EnemigoCaminante.Octorok;
import Logica.Entidades.Enemigos.EnemigoCaminante.Proyectil;
import Logica.Entidades.Enemigos.ErizoDeMar;
import Logica.Entidades.Enemigos.TrampaDeCuchillas;
import Logica.Entidades.Enemigos.Wizzrobe;
import Logica.Entidades.Enemigos.JefeDeNivel.MasterStalfos;
import Logica.Entidades.Enemigos.JefeDeNivel.StoneHinox;
import Logica.Entidades.Obstaculo.ObstaculoImpasable.Roca;
import Logica.Entidades.Obstaculo.ObstaculoImpasable.Agua;
import Logica.Entidades.Obstaculo.Pasto;
import Logica.Entidades.Obstaculo.SueloQuebradizo;
import Logica.Entidades.Obstaculo.CaidaAlVacio;
import Logica.Entidades.PowerUps.Rupia;
import Logica.Entidades.PowerUps.Corazon;
import Logica.Entidades.PowerUps.FragmentoCorazon;
import Logica.Entidades.PowerUps.Bellota;
import Logica.Entidades.PowerUps.ItemEspada;

public class FabricaEntidades {

	private static final float VELOCIDAD_PROYECTIL = 5.0f;
	private static final float DANIO_PROYECTIL = 0.5f;
	private static final int TAMANIO_PROYECTIL = 24;

	protected FabricaSprites fabricaSprites;

	public FabricaEntidades(FabricaSprites fabricaSprites) {
		this.fabricaSprites = fabricaSprites;
	}

	// Las entidades creadas despues de cambiar el tema usan el escenario de ese tema.
	public void setTema(String tema) {
		fabricaSprites.setTema(tema);
	}

	public Link crearLink(int x, int y) {
		Link link = new Link(x, y);
		link.setSprite(fabricaSprites.crearSpriteLink());
		return link;
	}

	public Moblin crearMoblin(int x, int y) {
		Moblin entidad = new Moblin(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteMoblin());
		return entidad;
	}

	public MoblinConEspadaYEscudo crearMoblinConEspadaYEscudo(int x, int y) {
		MoblinConEspadaYEscudo entidad = new MoblinConEspadaYEscudo(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteMoblinConEspadaYEscudo());
		return entidad;
	}

	public Octorok crearOctorok(int x, int y) {
		Octorok entidad = new Octorok(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteOctorok());
		return entidad;
	}

	public ErizoDeMar crearErizoDeMar(int x, int y) {
		ErizoDeMar entidad = new ErizoDeMar(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteErizoDeMar());
		return entidad;
	}

	public TrampaDeCuchillas crearTrampaDeCuchillas(int x, int y) {
		TrampaDeCuchillas entidad = new TrampaDeCuchillas(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteTrampaDeCuchillas());
		return entidad;
	}

	public Wizzrobe crearWizzrobe(int x, int y) {
		Wizzrobe entidad = new Wizzrobe(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteWizzrobe());
		return entidad;
	}

	public MasterStalfos crearMasterStalfos(int x, int y) {
		MasterStalfos entidad = new MasterStalfos(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteMasterStalfos());
		return entidad;
	}

	public StoneHinox crearStoneHinox(int x, int y) {
		StoneHinox entidad = new StoneHinox(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteStoneHinox());
		entidad.setFabricaEntidades(this);
		return entidad;
	}

	public Proyectil crearRocaLanzada(int x, int y, float direccionX, float direccionY, float velocidad, float danio) {
		Proyectil roca = new Proyectil(x, y, direccionX, direccionY, velocidad, danio);
		roca.setSprite(fabricaSprites.crearSpriteRocaLanzada());
		return roca;
	}

	public Proyectil crearProyectilOctorok(int x, int y, int direccionX, int direccionY) {
		Proyectil piedra = new Proyectil(x, y, direccionX, direccionY, VELOCIDAD_PROYECTIL, DANIO_PROYECTIL, TAMANIO_PROYECTIL);
		piedra.setSprite(fabricaSprites.crearSpriteProyectilOctorok());
		return piedra;
	}

	public Proyectil crearProyectilWizzrobe(int x, int y, int direccionX, int direccionY) {
		Proyectil rayo = new Proyectil(x, y, direccionX, direccionY, VELOCIDAD_PROYECTIL, DANIO_PROYECTIL, TAMANIO_PROYECTIL);
		rayo.setSprite(fabricaSprites.crearSpriteProyectilWizzrobe(direccionX, direccionY));
		return rayo;
	}

	public Roca crearRoca(int x, int y) {
		Roca entidad = new Roca(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteRoca());
		return entidad;
	}

	public Roca crearPared(int x, int y, String tipo) {
		// La pared de la habitacion es una roca con el dibujo de pared que corresponde
		// a su lado (arriba, abajo, izquierda, derecha o una esquina).
		Roca pared = new Roca(x, y);
		pared.setSprite(fabricaSprites.crearSpritePared(tipo));
		return pared;
	}

	public Agua crearAgua(int x, int y) {
		Agua entidad = new Agua(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteAgua());
		return entidad;
	}

	public Pasto crearPasto(int x, int y) {
		Pasto entidad = new Pasto(x, y);
		entidad.setSprite(fabricaSprites.crearSpritePasto());
		return entidad;
	}

	public SueloQuebradizo crearSueloQuebradizo(int x, int y) {
		SueloQuebradizo entidad = new SueloQuebradizo(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteSueloQuebradizo());
		entidad.setSpriteCaida(fabricaSprites.crearSpriteCaidaAlVacio());
		return entidad;
	}

	public CaidaAlVacio crearCaidaAlVacio(int x, int y) {
		CaidaAlVacio entidad = new CaidaAlVacio(x, y);
		entidad.setSprite(fabricaSprites.crearSpriteCaidaAlVacio());
		return entidad;
	}

	public Rupia crearRupia(int x, int y) {
		int cantidad = 1 + (int) (Math.random() * 5);
		Rupia rupia = new Rupia(cantidad);
		return ubicar(rupia, x, y, fabricaSprites.crearSpriteRupia());
	}

	public Corazon crearCorazon(int x, int y) {
		Corazon entidad = new Corazon();
		return ubicar(entidad, x, y, fabricaSprites.crearSpriteCorazon());
	}

	public FragmentoCorazon crearFragmentoCorazon(int x, int y) {
		FragmentoCorazon entidad = new FragmentoCorazon();
		return ubicar(entidad, x, y, fabricaSprites.crearSpriteFragmentoCorazon());
	}

	public Bellota crearBellota(int x, int y) {
		Bellota entidad = new Bellota();
		return ubicar(entidad, x, y, fabricaSprites.crearSpriteBellota());
	}

	public ItemEspada crearItemEspada(int x, int y) {
		ItemEspada entidad = new ItemEspada();
		return ubicar(entidad, x, y, fabricaSprites.crearSpriteEspada());
	}

	private <T extends Entidad> T ubicar(T entidad, int x, int y, Sprite sprite) {
		entidad.setSprite(sprite);
		entidad.setPosicion(x, y);
		return entidad;
	}
}
