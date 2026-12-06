package Logica.Entidades.Enemigos.EnemigoCaminante;

import Logica.Colisiones.Colisionable;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class Octorok extends Entidad implements EnemigoCaminante {

    private static final int TICKS_POR_CUADRO = 12;
    private static final int TICKS_ENTRE_DISPAROS = 90;
    private static final int TOLERANCIA_ALINEACION = 20;
    private static final int ALCANCE_DISPARO = 7 * TAMANIO;
    private static final int TAMANIO_PROYECTIL = 24;

    // Estados del sprite (FabricaSprites.crearSpriteOctorok()).
    private static final int SPRITE_ABAJO = 0;
    private static final int SPRITE_ARRIBA = 1;
    private static final int SPRITE_COSTADO = 2;

    protected int vida;
    protected int velocidad;
    protected float danio;
    protected int puntaje;
    protected double probabilidadDrop;
    protected int direccionX;
    protected int direccionY;
    protected int pasosRestantes;
    protected int ticksCaminando;
    protected int ticksDesdeDisparo;

    public Octorok(int x, int y) {
        super(x, y);
        this.vida = 1;
        this.velocidad = 1;
        this.danio = 0.5f;
        this.puntaje = 150;
        this.probabilidadDrop = 0.40;
        this.direccionY = 1;
        this.ticksDesdeDisparo = TICKS_ENTRE_DISPAROS / 2;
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

    public void mover() {
        caminarAleatoriamente();
    }

    public void caminarAleatoriamente() {
        if (pasosRestantes <= 0) {
            elegirDireccionAleatoria();
        }
        int nuevaX = this.x + direccionX * this.velocidad;
        int nuevaY = this.y + direccionY * this.velocidad;
        if (intentarMoverA(nuevaX, nuevaY)) {
            pasosRestantes--;
            ticksCaminando++;
        } else {
            pasosRestantes = 0;
        }
    }

    @Override
    public void reaccionarABloqueo() {
        pasosRestantes = 0;
    }

    protected void elegirDireccionAleatoria() {
        int direccion = (int) (Math.random() * 4); // 0: arriba, 1: derecha, 2: abajo, 3: izquierda
        direccionX = 0;
        direccionY = 0;
        if (direccion == 0) {
            direccionY = -1;
        } else if (direccion == 1) {
            direccionX = 1;
        } else if (direccion == 2) {
            direccionY = 1;
        } else {
            direccionX = -1;
        }
        pasosRestantes = 30 + (int) (Math.random() * 60);
    }

    public void actualizar() {
        mover();
        ticksDesdeDisparo++;
        if (ticksDesdeDisparo >= TICKS_ENTRE_DISPAROS) {
            disparar(escena.getLink());
        }
        actualizarSprite();
    }

    public void disparar(Link l) {
        int deltaX = l.getX() - x;
        int deltaY = l.getY() - y;
        int tiroX = 0;
        int tiroY = 0;
        if (Math.abs(deltaY) < TOLERANCIA_ALINEACION && Math.abs(deltaX) <= ALCANCE_DISPARO) {
            tiroX = Integer.signum(deltaX);
        } else if (Math.abs(deltaX) < TOLERANCIA_ALINEACION && Math.abs(deltaY) <= ALCANCE_DISPARO) {
            tiroY = Integer.signum(deltaY);
        }
        if (tiroX == 0 && tiroY == 0) {
            return;
        }
        direccionX = tiroX;
        direccionY = tiroY;
        ticksDesdeDisparo = 0;
        GestorSonido.reproducir(Math.random() < 0.5 ? Sonido.getPoke1() : Sonido.getPoke2());
        int centro = (TAMANIO - TAMANIO_PROYECTIL) / 2;
        escena.agregarEntidad(escena.getFabricaEntidades().crearProyectilOctorok(
                x + centro + tiroX * centro, y + centro + tiroY * centro, tiroX, tiroY));
    }

    protected void actualizarSprite() {
        int paso = (ticksCaminando / TICKS_POR_CUADRO) % 2;
        int estado;
        boolean espejado;
        if (direccionX != 0) {
            estado = SPRITE_COSTADO + paso;
            espejado = direccionX > 0;
        } else {
            estado = direccionY < 0 ? SPRITE_ARRIBA : SPRITE_ABAJO;
            espejado = paso == 1;
        }
        if (sprite.getEstadoActual() != estado || sprite.getEspejadoHorizontal() != espejado) {
            sprite.setEstadoActual(estado);
            sprite.setEspejadoHorizontal(espejado);
            notificarCambio();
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
