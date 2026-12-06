package Logica.Entidades.Enemigos.JefeDeNivel;

import Logica.Entidades.Enemigos.Enemigo;
import Logica.Entidades.Link;

public interface JefeDeNivel extends Enemigo {
    public void atacar(Link l);
    public boolean estaVulnerable();
    public void setObjetivo(Link l);
    public boolean estaDestruido();
}
