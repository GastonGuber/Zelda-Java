package Logica.Entidades.Enemigos;

import Logica.Colisiones.Colisionable;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;
import Logica.Entidades.Entidad;

public class ErizoDeMar extends Entidad implements Enemigo {
    protected int vida;
    protected float danio;
    protected int puntaje;
    protected double probabilidadDrop;

    public ErizoDeMar(int x, int y) {
        super(x, y);
        this.vida = 1;
        this.danio = 0.5f;
        this.puntaje = 50;
        this.probabilidadDrop = 0.2; 
    }

    public int getPuntaje(){
        return this.puntaje;
    }
    
    public void colisionarCon(Link l) {
        l.recibirAtaque(this.danio);
    }

    public void recibirImpacto() {
        if (estaDestruido()) {
            return;
        }

        vida--;
        GestorSonido.reproducirSuperpuesto(Sonido.getEnemyHit());

        if (vida <= 0) {
            GestorSonido.reproducirSuperpuesto(Sonido.getEnemyKill());
            soltarConsumible();
            escena.enemigoDerrotado(x, y);
            destruir();
        }

        notificarCambio();
    }

    public void soltarConsumible() {
        if (Math.random() <= this.probabilidadDrop) {
            escena.soltarConsumible(x, y);
        }
    }

    public void mover(){
    }

    @Override
    public void reaccionarABloqueo() {
    }

    @Override
    public void chocar(Colisionable colisionable) {
        colisionable.afectar(this);
    }

    @Override
    public void afectar(Link link) {
        aplicarContactoConLink(link);
    }
}
