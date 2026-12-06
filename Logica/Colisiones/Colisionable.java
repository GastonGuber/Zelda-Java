package Logica.Colisiones;

import Logica.Entidades.Link;
import Logica.Entidades.Enemigos.Enemigo;
import Logica.Entidades.Enemigos.EnemigoCaminante.Proyectil;

public interface Colisionable {
	public void afectar(Link link);
	public void afectar(Enemigo enemigo);
	public void afectar(Proyectil proyectil);
}
