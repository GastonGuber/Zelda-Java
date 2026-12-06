package Logica.Entidades;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import GUI.Sprites.Sprite;
import Logica.Escena;
import Logica.Observer;
import Logica.Colisiones.Colisionable;
import Logica.Colisiones.Colisionador;
import Logica.Colisiones.Hitbox;
import Logica.Entidades.Enemigos.Enemigo;
import Logica.Entidades.Enemigos.EnemigoCaminante.Proyectil;

public abstract class Entidad implements Colisionador, Colisionable {

	protected static final int TAMANIO = 48;
	protected static final int MARGEN_HITBOX = 4;
	protected static final int TAMANIO_HITBOX = TAMANIO - MARGEN_HITBOX * 2;

	protected Sprite sprite;
	protected int x;
	protected int y;
	protected int xAnterior;
	protected int yAnterior;
	protected Escena escena;
	protected List<Observer> observers;
	protected Hitbox hitbox;
	protected boolean destruido;

	protected Entidad(int x, int y) {
		this.x = x;
		this.y = y;
		this.xAnterior = x;
		this.yAnterior = y;
		this.observers = new CopyOnWriteArrayList<Observer>();
		this.hitbox = new Hitbox(x + MARGEN_HITBOX, y + MARGEN_HITBOX,
				TAMANIO_HITBOX, TAMANIO_HITBOX);
		this.destruido = false;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	public void guardarPosicionAnterior() {
		xAnterior = this.x;
		yAnterior = this.y;
	}

	public void setPosicion(int x, int y) {
		int desplazamientoHitboxX = hitbox.getX() - this.x;
		int desplazamientoHitboxY = hitbox.getY() - this.y;
		this.x = x;
		this.y = y;
		hitbox.setPosicion(x + desplazamientoHitboxX, y + desplazamientoHitboxY);
		notificarCambio();
	}

	public void revertirPosicion() {
		int desplazamientoHitboxX = hitbox.getX() - this.x;
		int desplazamientoHitboxY = hitbox.getY() - this.y;
		this.x = xAnterior;
		this.y = yAnterior;
		hitbox.setPosicion(x + desplazamientoHitboxX, y + desplazamientoHitboxY);
		notificarCambio();
	}

	protected boolean intentarMoverA(int nuevaX, int nuevaY) {
		if (!escena.contienePosicion(nuevaX, nuevaY)) {
			return false;
		}
		guardarPosicionAnterior();
		setPosicion(nuevaX, nuevaY);
		escena.resolverChoquesIniciadosPor(this);
		return x == nuevaX && y == nuevaY && !estaDestruido();
	}

	public Sprite getSprite() {
		return sprite;
	}

	public void setSprite(Sprite sprite) {
		this.sprite = sprite;
	}

	public Escena getEscena() {
		return escena;
	}

	public void setEscena(Escena escena) {
		this.escena = escena;
	}

	public Hitbox getHitbox() {
		return hitbox;
	}

	public boolean estaDestruido() {
		return destruido;
	}

	public void destruir() {
		destruido = true;
		notificarCambio();
	}

	public void actualizar() {
	}

	public void recibirImpacto() {
	}

	public int getPuntaje() {
		return 0;
	}

	public void chocar(Colisionable colisionable) {
	}

	public void afectar(Link link) {
	}

	public void afectar(Enemigo enemigo) {
	}

	public void afectar(Proyectil proyectil) {
	}

	public void reaccionarABloqueo() {
	}

	public void agregarObserver(Observer o) {
		observers.add(o);
	}

	public void quitarObserver(Observer o) {
		observers.remove(o);
	}

	public void quitarObservers() {
		observers.clear();
	}

	public void notificarCambio() {
		for (Observer observer : observers) {
			observer.actualizar();
		}
	}
}
