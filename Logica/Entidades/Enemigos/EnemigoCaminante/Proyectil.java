package Logica.Entidades.Enemigos.EnemigoCaminante;

import Logica.Colisiones.Colisionable;
import Logica.Colisiones.Hitbox;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;

public class Proyectil extends Entidad {

    protected float velocidad;
    protected float danio;
    protected boolean activo;
    protected float direccionX;
    protected float direccionY;

    public Proyectil(int x, int y, float direccionX, float direccionY, float velocidad, float danio) {
        super(x, y);
        this.velocidad = velocidad;
        this.danio = danio;
        this.direccionX= direccionX;
        this.direccionY= direccionY;
        this.activo = true;
    }

    public Proyectil(int x, int y, float direccionX, float direccionY, float velocidad, float danio, int tamanio) {
        this(x, y, direccionX, direccionY, velocidad, danio);
        this.hitbox = new Hitbox(x, y, tamanio, tamanio);
    }

    public void actualizar() {
        if (!activo) {
            return;
        }

        int nuevaX = x + (int) (direccionX * velocidad);
        int nuevaY = y + (int) (direccionY * velocidad);

        if (!intentarMoverA(nuevaX, nuevaY)) {
            desactivar();
        }
    }

    @Override
    public void chocar(Colisionable colisionable) {
        if (activo) {
            colisionable.afectar(this);
        }
    }

    @Override
    public void afectar(Link link) {
        if (activo) {
            link.recibirAtaque(danio);
            desactivar();
        }
    }

    public void desactivar(){
        this.activo = false;
        notificarCambio();
    }

    public boolean estaDestruido(){
        return !this.activo;
    }
}
