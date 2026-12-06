package Logica.Entidades.Enemigos.JefeDeNivel;

import Logica.Colisiones.Colisionable;
import Logica.Colisiones.Hitbox;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Logica.Entidades.Enemigos.Enemigo;
import Logica.Entidades.Enemigos.EnemigoCaminante.Proyectil;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class MasterStalfos extends Entidad implements JefeDeNivel {

    private static final int VIDA_INICIAL = 5;
    private static final int TAMANIO_HITBOX_JEFE = 56;
    private static final int VELOCIDAD = 2;
    private static final int DURACION_INVULNERABILIDAD = 60;
    private static final int INTERVALO_FOTOGRAMA_CAMINAR = 9;
    private static final int ALCANCE_ESPADA = 40;
    private static final int DISTANCIA_PARA_ATACAR = 85;
    private static final int FOTOGRAMAS_PRIMER_ATAQUE = 7;
    private static final int FOTOGRAMAS_SEGUNDO_ATAQUE = 4;
    private static final int TICKS_POR_FOTOGRAMA_ATAQUE = 6;
    private static final int ESPERA_ENTRE_ATAQUES = 40;
    private static final int TICKS_POR_FOTOGRAMA_DERROTA = 6;
    private static final int FOTOGRAMAS_DERROTA = 5;

    // Estados definidos en FabricaSprites.crearSpriteMasterStalfos().
    private static final int SPRITE_CAMINAR = 0;
    private static final int SPRITE_PRIMER_ATAQUE = 3;
    private static final int SPRITE_SEGUNDO_ATAQUE = 10;
    private static final int SPRITE_GOLPEADO = 14;
    private static final int SPRITE_DERROTA = 15;

    private int vida = VIDA_INICIAL;
    private final int puntaje = 5000;
    private final float danioContacto = 0.5f;
    private final float danioEspada = 1.0f;
    private Link objetivo;
    private boolean invulnerable;
    private boolean muriendo;
    private boolean atacando;
    private boolean segundoAtaque;
    private boolean espadaImpactoAplicado;
    private boolean caminando;
    private int ticksInvulnerable;
    private int ticksAnimacion;
    private int ticksAtaque;
    private int ticksEspera;
    private int ticksDerrota;
    private int direccionX;
    private int direccionY = 1;

    public MasterStalfos(int x, int y) {
        super(x, y);
        hitbox = new Hitbox(x + MARGEN_HITBOX, y + MARGEN_HITBOX,
                TAMANIO_HITBOX_JEFE, TAMANIO_HITBOX_JEFE);
    }

    public int getVida() {
        return vida;
    }

    @Override
    public int getPuntaje() {
        return puntaje;
    }

    public float getDanioContacto() {
        return danioContacto;
    }

    public float getDanioEspada() {
        return danioEspada;
    }

    public int getDireccionX() {
        return direccionX;
    }

    public int getDireccionY() {
        return direccionY;
    }

    public Link getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(Link link) {
        objetivo = link;
    }

    @Override
    public boolean estaVulnerable() {
        return !invulnerable && !muriendo && !estaDestruido();
    }

    @Override
    public void colisionarCon(Link link) {
        if (!muriendo) {
            link.recibirAtaque(danioContacto);
        }
    }

    @Override
    public void reaccionarABloqueo() {
    }

    @Override
    public void recibirImpacto() {
        if (!estaVulnerable()) return;
        vida--;
        GestorSonido.reproducirSuperpuesto(Sonido.getEnemyHit());
        invulnerable = true;
        ticksInvulnerable = 0;
        atacando = false;
        ticksEspera = ESPERA_ENTRE_ATAQUES;
        if (vida == 0) {
            GestorSonido.reproducirSuperpuesto(Sonido.getEnemyKill());
            muriendo = true;
            ticksDerrota = 0;
            // La entidad sigue visible hasta que termina la animacion de derrota.
            objetivo.sumarPuntaje(puntaje);
        }
        actualizarSprite();
    }

    @Override
    public void soltarConsumible() {
        getEscena().soltarConsumible(getX(), getY());
    }

    @Override
    public void actualizar() {
        if (estaDestruido()) return;
        ticksAnimacion++;
        if (muriendo) {
            if (++ticksDerrota >= FOTOGRAMAS_DERROTA * TICKS_POR_FOTOGRAMA_DERROTA) {
                soltarConsumible();
                getEscena().enemigoDerrotado(getX(), getY());
                destruir();
            } else {
                actualizarSprite();
            }
            return;
        }
        if (invulnerable && ++ticksInvulnerable >= DURACION_INVULNERABILIDAD) {
            invulnerable = false;
            ticksInvulnerable = 0;
        }
        caminando = false;
        if (atacando) {
            avanzarAtaque();
        } else {
            if (ticksEspera > 0) ticksEspera--;
            mover();
            if (ticksEspera == 0 && estaEnAlcance(objetivo)) {
                atacar(objetivo);
            }
        }
        actualizarSprite();
    }

    @Override
    public void mover() {
        if (muriendo || atacando) return;
        moverHaciaObjetivo();
        actualizarSprite();
    }

    private void moverHaciaObjetivo() {
        int deltaX = objetivo.getX() - getX();
        int deltaY = objetivo.getY() - getY();
        int pasoX = Integer.signum(deltaX) * Math.min(VELOCIDAD, Math.abs(deltaX));
        int pasoY = Integer.signum(deltaY) * Math.min(VELOCIDAD, Math.abs(deltaY));
        // Cambia el eje prioritario para poder rodear obstaculos.
        if ((ticksAnimacion / 30) % 2 == 0) {
            moverEnEje(pasoX, 0);
            moverEnEje(0, pasoY);
        } else {
            moverEnEje(0, pasoY);
            moverEnEje(pasoX, 0);
        }
    }

    private boolean moverEnEje(int pasoX, int pasoY) {
        if (pasoX == 0 && pasoY == 0) return false;
        int nuevaX = getX() + pasoX;
        int nuevaY = getY() + pasoY;
        Hitbox cuerpo = getHitbox();
        Hitbox destino = new Hitbox(nuevaX + cuerpo.getX() - getX(),
                nuevaY + cuerpo.getY() - getY(), cuerpo.getAncho(), cuerpo.getAlto());
        if (destino.intersectaCon(objetivo.getHitbox())) {
            return false;
        }
        if (!intentarMoverA(nuevaX, nuevaY)) {
            return false;
        }
        direccionX = Integer.signum(pasoX);
        direccionY = Integer.signum(pasoY);
        caminando = true;
        return true;
    }

    @Override
    public void atacar(Link link) {
        if (muriendo || atacando) return;
        int deltaX = link.getX() - getX();
        int deltaY = link.getY() - getY();
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            direccionX = Integer.signum(deltaX);
            direccionY = 0;
        } else {
            direccionX = 0;
            direccionY = Integer.signum(deltaY);
        }
        objetivo = link;
        atacando = true;
        segundoAtaque = !segundoAtaque;
        espadaImpactoAplicado = false;
        ticksAtaque = 0;
        actualizarSprite();
    }

    private void avanzarAtaque() {
        int fotograma = ++ticksAtaque / TICKS_POR_FOTOGRAMA_ATAQUE;
        int fotogramaImpacto = segundoAtaque ? 1 : 4;
        int cantidadFotogramas = segundoAtaque
                ? FOTOGRAMAS_SEGUNDO_ATAQUE : FOTOGRAMAS_PRIMER_ATAQUE;
        if (fotograma >= cantidadFotogramas) {
            atacando = false;
            ticksAtaque = 0;
            ticksEspera = ESPERA_ENTRE_ATAQUES;
        } else if (fotograma == fotogramaImpacto && !espadaImpactoAplicado) {
            espadaImpactoAplicado = true;
            atacarConEspada(objetivo);
        }
    }

    public void atacarConEspada(Link link) {
        if (crearHitboxEspada().intersectaCon(link.getHitbox())) {
            link.recibirAtaque(danioEspada);
            GestorSonido.reproducir(Math.random() < 0.5 ? Sonido.getSword1() : Sonido.getSword2());
        }
    }

    private Hitbox crearHitboxEspada() {
        Hitbox cuerpo = getHitbox();
        int hx = cuerpo.getX(), hy = cuerpo.getY();
        int ancho = cuerpo.getAncho(), alto = cuerpo.getAlto();
        if (direccionX > 0) return new Hitbox(hx + ancho, hy, ALCANCE_ESPADA, alto);
        if (direccionX < 0) return new Hitbox(hx - ALCANCE_ESPADA, hy, ALCANCE_ESPADA, alto);
        if (direccionY < 0) return new Hitbox(hx, hy - ALCANCE_ESPADA, ancho, ALCANCE_ESPADA);
        return new Hitbox(hx, hy + alto, ancho, ALCANCE_ESPADA);
    }

    private boolean estaEnAlcance(Link link) {
        return Math.abs(link.getX() - getX()) <= DISTANCIA_PARA_ATACAR
                && Math.abs(link.getY() - getY()) <= DISTANCIA_PARA_ATACAR;
    }

    private void actualizarSprite() {
        boolean cambioEspejo = getSprite().getEspejadoHorizontal() != (direccionX < 0);
        getSprite().setEspejadoHorizontal(direccionX < 0);
        int estado;
        if (muriendo) {
            estado = SPRITE_DERROTA + Math.min(FOTOGRAMAS_DERROTA - 1,
                    ticksDerrota / TICKS_POR_FOTOGRAMA_DERROTA);
        } else if (invulnerable && (ticksInvulnerable / 6) % 2 == 0) {
            estado = SPRITE_GOLPEADO;
        } else if (atacando) {
            int inicio = segundoAtaque ? SPRITE_SEGUNDO_ATAQUE : SPRITE_PRIMER_ATAQUE;
            estado = inicio + ticksAtaque / TICKS_POR_FOTOGRAMA_ATAQUE;
        } else {
            estado = SPRITE_CAMINAR + (caminando
                    ? (ticksAnimacion / INTERVALO_FOTOGRAMA_CAMINAR) % 3 : 0);
        }
        if (getSprite().getEstadoActual() != estado || cambioEspejo) {
            getSprite().setEstadoActual(estado);
            notificarCambio();
        }
    }

    @Override
    public void chocar(Colisionable colisionable) {
        colisionable.afectar(this);
    }

    @Override
    public void afectar(Link link) {
        if (!muriendo) {
            aplicarContactoConLink(link);
        }
    }

    @Override
    public void afectar(Enemigo enemigo) {
        if (!muriendo) {
            enemigo.revertirPosicion();
            enemigo.reaccionarABloqueo();
        }
    }

    @Override
    public void afectar(Proyectil proyectil) {
        if (!muriendo) {
            proyectil.desactivar();
        }
    }
}
