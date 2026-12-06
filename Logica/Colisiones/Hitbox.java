package Logica.Colisiones;

public class Hitbox {

	protected int x;
	protected int y;
	protected int ancho;
	protected int alto;

	public Hitbox(int x, int y, int ancho, int alto) {
		this.x = x;
		this.y = y;
		this.ancho = ancho;
		this.alto = alto;
	}

	public boolean intersectaCon(Hitbox otro) {
		return x < otro.x + otro.ancho && otro.x < x + ancho
				&& y < otro.y + otro.alto && otro.y < y + alto;
	}

	public void setPosicion(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	public int getAncho() {
		return ancho;
	}

	public int getAlto() {
		return alto;
	}
}
