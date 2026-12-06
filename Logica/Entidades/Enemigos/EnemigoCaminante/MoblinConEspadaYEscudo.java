package Logica.Entidades.Enemigos.EnemigoCaminante  ;

import Logica.Colisiones.Colisionable;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class MoblinConEspadaYEscudo extends Entidad implements EnemigoCaminante {

    private static final int TICKS_POR_CUADRO = 12;
    private static final int VELOCIDAD_EMBESTIDA = 4;
    private static final int DURACION_EMBESTIDA = 40;
    private static final int DESCANSO_TRAS_EMBESTIDA = 60;
    private static final int TOLERANCIA_ALINEACION = TAMANIO / 2;
    private static final int ALCANCE_EMBESTIDA = 8 * TAMANIO;

    // Estados del sprite (FabricaSprites.crearSpriteMoblinConEspadaYEscudo()).
    private static final int SPRITE_CAMINAR = 0;
    private static final int SPRITE_EMBESTIDA_IZQUIERDA = 2;
    private static final int SPRITE_EMBESTIDA_DERECHA = 4;
    private static final int SPRITE_EMBESTIDA_ARRIBA = 6;

    protected int vida;
    protected int velocidad;
    protected float danio;
    protected int puntaje;
    protected double probabilidadDrop;
    protected boolean embistiendo;
    protected int direccionX;
    protected int direccionY;
    protected int pasosRestantes;
    protected int ticksCaminando;
    protected int ticksEmbistiendo;
    protected int descanso;

    public MoblinConEspadaYEscudo(int x, int y) {
        super(x, y);
        this.vida = 2;
        this.velocidad = 1;
        this.danio = 0.5f;
        this.puntaje = 300;
        this.probabilidadDrop = 0.50;
        this.embistiendo = false;
        this.direccionY = 1;
    }

    public int getPuntaje() {
        return this.puntaje;
    }

    public void colisionarCon(Link l) {
        l.recibirAtaque(this.danio);
    }

    // Si Link le pega de frente, el escudo bloquea la espada. De costado o de atras recibe el golpe.
    public void recibirImpacto() {
        if (estaDestruido()) {
            return;
        }
        if (bloqueaGolpeDe(escena.getLink())) {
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

    protected boolean bloqueaGolpeDe(Link l) {
        int deltaX = l.getX() - x;
        int deltaY = l.getY() - y;
        int haciaAdelante = deltaX * direccionX + deltaY * direccionY;
        int deCostado = Math.abs(deltaX * direccionY - deltaY * direccionX);
        return haciaAdelante > 0 && deCostado < TAMANIO;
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
        if (embistiendo) {
            avanzarEmbestida();
        } else {
            if (descanso > 0) {
                descanso--;
            } else {
                embestir(escena.getLink());
            }
            if (!embistiendo) {
                mover();
            }
        }
        actualizarSprite();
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
        if (embistiendo) {
            embistiendo = false;
            descanso = DESCANSO_TRAS_EMBESTIDA;
        }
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

    public void embestir(Link l) {
        int deltaX = l.getX() - x;
        int deltaY = l.getY() - y;
        boolean mismaFila = Math.abs(deltaY) < TOLERANCIA_ALINEACION && Math.abs(deltaX) <= ALCANCE_EMBESTIDA;
        boolean mismaColumna = Math.abs(deltaX) < TOLERANCIA_ALINEACION && Math.abs(deltaY) <= ALCANCE_EMBESTIDA;
        if (mismaFila && deltaX != 0) {
            direccionX = Integer.signum(deltaX);
            direccionY = 0;
        } else if (mismaColumna && deltaY != 0) {
            direccionX = 0;
            direccionY = Integer.signum(deltaY);
        } else {
            return;
        }
        this.embistiendo = true;
        this.ticksEmbistiendo = 0;
        notificarCambio();
    }

    protected void avanzarEmbestida() {
        ticksEmbistiendo++;
        int nuevaX = x + direccionX * VELOCIDAD_EMBESTIDA;
        int nuevaY = y + direccionY * VELOCIDAD_EMBESTIDA;
        if (ticksEmbistiendo <= DURACION_EMBESTIDA && intentarMoverA(nuevaX, nuevaY)) {
            return;
        }
        embistiendo = false;
        descanso = DESCANSO_TRAS_EMBESTIDA;
        pasosRestantes = 0;
    }

    protected void actualizarSprite() {
        int estado;
        if (embistiendo) {
            int paso = (ticksEmbistiendo / (TICKS_POR_CUADRO / 2)) % 2;
            if (direccionX < 0) {
                estado = SPRITE_EMBESTIDA_IZQUIERDA + paso;
            } else if (direccionX > 0) {
                estado = SPRITE_EMBESTIDA_DERECHA + paso;
            } else if (direccionY < 0) {
                estado = SPRITE_EMBESTIDA_ARRIBA + paso;
            } else {
                estado = SPRITE_CAMINAR + paso;
            }
        } else {
            estado = SPRITE_CAMINAR + (ticksCaminando / TICKS_POR_CUADRO) % 2;
        }
        if (sprite.getEstadoActual() != estado) {
            sprite.setEstadoActual(estado);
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
