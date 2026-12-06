package Logica.Entidades.Enemigos;

import Logica.Colisiones.Colisionable;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;
import Logica.Entidades.Entidad;

public class TrampaDeCuchillas extends Entidad implements Enemigo {

    private static final int VELOCIDAD_REGRESO = 2;
    private static final int TOLERANCIA_ALINEACION = 20;
    private static final int DISTANCIA_MAXIMA = 6 * TAMANIO;
    // Al empezar (o reintentar) el nivel espera un segundo, asi no golpea a Link apenas aparece.
    private static final int TICKS_ESPERA_INICIAL = 60;

    protected int velocidad;
    protected float danio;
    protected boolean atacando;
    protected boolean volviendo;
    protected int dirX;
    protected int dirY;
    protected int origenX;
    protected int origenY;
    protected int espera;

    public TrampaDeCuchillas(int x, int y) {
        super(x, y);
        this.velocidad = 6;
        this.danio = 0.5f;
        this.atacando = false;
        this.volviendo = false;
        this.dirX = 0;
        this.dirY = 0;
        this.origenX = x;
        this.origenY = y;
        this.espera = TICKS_ESPERA_INICIAL;
    }

    public int getPuntaje(){
        return 0;
    }

    public void colisionarCon(Link l) {
        l.recibirAtaque(this.danio);
    }

    public void recibirImpacto(){
    }

    public void soltarConsumible() {
    }

    @Override
    public void actualizar() {
        if (espera > 0) {
            espera--;
        } else if (atacando) {
            avanzarAtaque();
        } else if (volviendo) {
            volverAlOrigen();
        } else {
            abalanzarse(escena.getLink());
        }
    }

    public void mover(){
    }

    public void abalanzarse(Link l) {
        if (this.atacando || this.volviendo) {
            return;
        }
        if (Math.abs(this.y - l.getY()) < TOLERANCIA_ALINEACION) {
            this.dirY = 0;
            this.dirX = (l.getX() > this.x) ? 1 : -1;
            this.atacando = true;
            GestorSonido.reproducir(Sonido.getSpikePush());
        } else if (Math.abs(this.x - l.getX()) < TOLERANCIA_ALINEACION) {
            this.dirX = 0;
            this.dirY = (l.getY() > this.y) ? 1 : -1;
            this.atacando = true;
            GestorSonido.reproducir(Sonido.getSpikePush());
        }
    }

    protected void avanzarAtaque() {
        int nuevaX = x + dirX * velocidad;
        int nuevaY = y + dirY * velocidad;
        boolean dentroDelAlcance = Math.abs(nuevaX - origenX) + Math.abs(nuevaY - origenY) <= DISTANCIA_MAXIMA;
        if (dentroDelAlcance && intentarMoverA(nuevaX, nuevaY)) {
            return;
        }
        atacando = false;
        volviendo = true;
    }

    protected void volverAlOrigen() {
        int pasoX = Math.max(-VELOCIDAD_REGRESO, Math.min(VELOCIDAD_REGRESO, origenX - x));
        int pasoY = Math.max(-VELOCIDAD_REGRESO, Math.min(VELOCIDAD_REGRESO, origenY - y));
        intentarMoverA(x + pasoX, y + pasoY);
        if (x == origenX && y == origenY) {
            volviendo = false;
        }
    }

    @Override
    public void reaccionarABloqueo() {
        if (atacando) {
            atacando = false;
            volviendo = true;
        }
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
