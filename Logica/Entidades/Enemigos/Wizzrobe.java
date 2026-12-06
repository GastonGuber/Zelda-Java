package Logica.Entidades.Enemigos;

import Logica.Colisiones.Colisionable;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class Wizzrobe extends Entidad implements Enemigo{

    private static final int TICKS_ENTRE_TELETRANSPORTES = 150;
    private static final int TICKS_APARECIENDO = 20;
    private static final int TICKS_HASTA_DISPARO = 45;
    private static final int TICKS_INVULNERABLE_TRAS_GOLPE = 60;
    private static final int DISTANCIA_MINIMA_A_LINK = 2 * TAMANIO;
    private static final int INTENTOS_TELETRANSPORTE = 30;
    private static final int TAMANIO_PROYECTIL = 24;

    // Estados del sprite (FabricaSprites.crearSpriteWizzrobe()).
    private static final int SPRITE_FRENTE = 0;
    private static final int SPRITE_ESPALDA = 1;
    private static final int SPRITE_COSTADO = 2;
    private static final int SPRITE_APARECIENDO = 3;

    protected int vida;
    protected float danio;
    protected int puntaje;
    protected double probabilidadDrop;
    protected boolean invulnerable;
    protected int contadorTeleport;
    protected boolean disparoHecho;
    protected int mirandoX;
    protected int mirandoY;

    public Wizzrobe(int x, int y){
        super(x, y);
        this.vida = 2;
        this.danio = 0.5f;
        this.puntaje = 500;
        this.probabilidadDrop = 1;
        this.invulnerable = false;
        this.contadorTeleport = TICKS_APARECIENDO;
        this.mirandoY = 1;
    }

    public int getPuntaje(){
        return this.puntaje;
    }

    public void colisionarCon(Link l) {
        l.recibirAtaque(this.danio);
    }

    // Necesita dos golpes. Despues del primero queda invulnerable un segundo, hasta que
    // se teletransporta de nuevo.
    public void recibirImpacto(){
        if (estaDestruido() || this.invulnerable || estaApareciendo()) {
            return;
        }
        
        this.vida--;
        GestorSonido.reproducirSuperpuesto(Sonido.getEnemyHit());

        if (this.vida <= 0) {
            GestorSonido.reproducirSuperpuesto(Sonido.getEnemyKill());
            soltarConsumible();
            escena.enemigoDerrotado(x, y);
            destruir();
        } else {
            this.invulnerable = true;
            this.contadorTeleport = Math.max(this.contadorTeleport,
                    TICKS_ENTRE_TELETRANSPORTES - TICKS_INVULNERABLE_TRAS_GOLPE);
        }
        notificarCambio();
    }

    public void soltarConsumible() {
        if (Math.random() <= this.probabilidadDrop) {
            escena.soltarConsumible(x, y);
        }
    }

    @Override
    public void actualizar() {
        if (estaDestruido()) {
            return;
        }
        mover();
        Link link = escena.getLink();
        if (!estaApareciendo()) {
            mirarHacia(link);
            if (!disparoHecho && contadorTeleport >= TICKS_HASTA_DISPARO) {
                disparar(link);
            }
        }
        actualizarSprite();
    }

    public void mover(){
        this.contadorTeleport++;
        if(this.contadorTeleport>=TICKS_ENTRE_TELETRANSPORTES){
            teletransportar();
        }
    }

    protected boolean estaApareciendo() {
        return contadorTeleport < TICKS_APARECIENDO;
    }

    public void teletransportar(){
        GestorSonido.reproducir(Sonido.getPairoddTeleport());
        int columnas = escena.getLimiteX() / TAMANIO;
        int filas = escena.getLimiteY() / TAMANIO;
        Link link = escena.getLink();
        for (int intento = 0; intento < INTENTOS_TELETRANSPORTE; intento++) {
            int nuevaX = (1 + (int) (Math.random() * (columnas - 1))) * TAMANIO;
            int nuevaY = (1 + (int) (Math.random() * (filas - 1))) * TAMANIO;
            boolean lejosDeLink = Math.abs(link.getX() - nuevaX) + Math.abs(link.getY() - nuevaY) >= DISTANCIA_MINIMA_A_LINK;
            if (lejosDeLink && intentarMoverA(nuevaX, nuevaY)) {
                break;
            }
        }
        this.contadorTeleport = 0;
        this.disparoHecho = false;
        this.invulnerable = false;
        notificarCambio();
    }

    protected void mirarHacia(Link l) {
        int deltaX = l.getX() - this.x;
        int deltaY = l.getY() - this.y;
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            mirandoX = Integer.signum(deltaX);
            mirandoY = 0;
        } else {
            mirandoX = 0;
            mirandoY = deltaY < 0 ? -1 : 1;
        }
    }

    public void disparar(Link l) {
        disparoHecho = true;
        mirarHacia(l);
        GestorSonido.reproducir(Sonido.getStaffVireBeam());
        int centro = (TAMANIO - TAMANIO_PROYECTIL) / 2;
        escena.agregarEntidad(escena.getFabricaEntidades().crearProyectilWizzrobe(
                x + centro + mirandoX * centro, y + centro + mirandoY * centro, mirandoX, mirandoY));
        notificarCambio();
    }

    protected void actualizarSprite() {
        int estado;
        if (estaApareciendo()) {
            estado = SPRITE_APARECIENDO;
        } else if (mirandoX != 0) {
            estado = SPRITE_COSTADO;
        } else {
            estado = mirandoY < 0 ? SPRITE_ESPALDA : SPRITE_FRENTE;
        }
        boolean espejado = mirandoX > 0;
        if (sprite.getEstadoActual() != estado || sprite.getEspejadoHorizontal() != espejado) {
            sprite.setEstadoActual(estado);
            sprite.setEspejadoHorizontal(espejado);
            notificarCambio();
        }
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
