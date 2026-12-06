package Logica.Entidades.Enemigos.JefeDeNivel;

import Logica.Colisiones.Colisionable;
import Logica.Colisiones.Hitbox;
import Logica.Escena;
import Logica.FabricaEntidades;
import Logica.Entidades.Entidad;
import Logica.Entidades.Link;
import Logica.Entidades.Enemigos.EnemigoCaminante.Proyectil;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class StoneHinox extends Entidad implements JefeDeNivel {

    protected static final int TAMANIO_HITBOX_JEFE = 88;
    protected static final int INTERVALO_ATAQUE = 120;
    protected static final int VIDA_INICIAL = 10;
    protected static final int VELOCIDAD_EMBESTIDA = 6;
    protected static final int DURACION_MAXIMA_EMBESTIDA = 60;
    protected static final int DURACION_VULNERABILIDAD = 120;
    protected static final int DURACION_GOLPEADO = 10;
    protected static final int CANTIDAD_ROCAS_LANZADAS = 3;
    protected static final int INTERVALO_ENTRE_ROCAS = 20;
    protected static final int DURACION_GOLPE_PISO = 30;
    protected static final int ROCAS_AVALANCHA_MIN = 5;
    protected static final int ROCAS_AVALANCHA_MAX = 10;
    protected static final int CANTIDAD_MODOS_ATAQUE = 3;
    protected static final float VELOCIDAD_ROCAS = 5.0f;
    protected static final int INTERVALO_CAMBIO_DIRECCION = 40;
    // La sala del jefe mide 16 x 11 celdas.
    protected static final int ANCHO_ESCENA = 16 * Escena.getTamanioCelda();
    protected static final int ALTO_ESCENA = 11 * Escena.getTamanioCelda();
    protected static final int CENTRO_X = (ANCHO_ESCENA - TAMANIO_HITBOX_JEFE) / 2;
    protected static final int CENTRO_Y = (ALTO_ESCENA - TAMANIO_HITBOX_JEFE) / 2;

    // Estados definidos en FabricaSprites.crearSpriteStoneHinox().
    protected static final int SPRITE_CAMINAR = 0;
    protected static final int SPRITE_EMBESTIDA = 1;
    protected static final int SPRITE_VULNERABLE = 2;
    protected static final int SPRITE_LANZAR_ROCAS = 3;
    protected static final int SPRITE_GOLPE_PISO = 4;
    protected static final int SPRITE_GOLPEADO = 5;

    protected int vida;
    protected int velocidad;
    protected float danio;
    protected int puntaje;
    protected double probabilidadDrop;
    protected boolean invulnerable;
    protected boolean embistiendo;
    protected int contadorEmbestida;
    protected int contadorVulnerabilidad;
    protected int rocasPendientes;
    protected int contadorLanzamiento;
    protected float direccionRocasX;
    protected float direccionRocasY;
    protected boolean yendoAlCentro;
    protected boolean golpeandoPiso;
    protected int contadorGolpePiso;
    protected int ticksGolpeado;
    protected int direccionX;
    protected int direccionY;
    protected int contadorDireccion;
    protected int modoAtaque;
    protected int contadorAtaque;
    protected Link objetivo;
    protected FabricaEntidades fabricaEntidades;

    public StoneHinox(int x, int y) {
        super(x, y);
        this.hitbox = new Hitbox(x + MARGEN_HITBOX, y + MARGEN_HITBOX,
                TAMANIO_HITBOX_JEFE, TAMANIO_HITBOX_JEFE);
        this.vida = VIDA_INICIAL;
        this.velocidad = 2;
        this.danio = 1.0f;
        this.puntaje = 5000;
        this.probabilidadDrop = 1;
        this.invulnerable = true;
        this.embistiendo = false;
        this.contadorEmbestida = 0;
        this.contadorVulnerabilidad = 0;
        this.rocasPendientes = 0;
        this.contadorLanzamiento = 0;
        this.yendoAlCentro = false;
        this.golpeandoPiso = false;
        this.contadorGolpePiso = 0;
        this.ticksGolpeado = 0;
        this.direccionX = 0;
        this.direccionY = 1;
        this.contadorDireccion = 0;
        this.modoAtaque = 0;
        this.contadorAtaque = 0;
    }

    public int getPuntaje() {
        return this.puntaje;
    }

    public int getVida() {
        return this.vida;
    }

    public void setObjetivo(Link l) {
        this.objetivo = l;
    }

    public void setFabricaEntidades(FabricaEntidades fabricaEntidades) {
        this.fabricaEntidades = fabricaEntidades;
    }

    public boolean estaEmbistiendo() {
        return this.embistiendo;
    }

    @Override
    public void actualizar() {
        if (estaDestruido()) {
            return;
        }
        if (this.ticksGolpeado > 0) {
            this.ticksGolpeado--;
        }
        actualizarVulnerabilidad();
        if (this.golpeandoPiso) {
            golpearPiso();
        } else if (this.rocasPendientes > 0) {
            lanzarSiguienteRoca();
        } else if (!estaAtacando()) {
            this.contadorAtaque++;
            if (this.contadorAtaque >= INTERVALO_ATAQUE) {
                this.contadorAtaque = 0;
                atacar(this.objetivo);
            }
        }
        mover();
    }

    public boolean estaVulnerable() {
        return !this.invulnerable && !estaDestruido();
    }

    public void colisionarCon(Link l) {
        if (this.embistiendo) {
            l.recibirAtaque(this.danio);
        }
    }

    // Solo recibe danio en la ventana de vulnerabilidad que sigue a una embestida.
    public void recibirImpacto() {
        if (!estaVulnerable()) {
            return;
        }
        this.vida--;
        GestorSonido.reproducirSuperpuesto(Sonido.getEnemyHit());
        this.ticksGolpeado = DURACION_GOLPEADO;
        if (this.vida <= 0) {
            GestorSonido.reproducirSuperpuesto(Sonido.getEnemyKill());
            soltarConsumible();
            this.escena.enemigoDerrotado(this.x, this.y);
            destruir();
        }
        actualizarSprite();
        notificarCambio();
    }

    public void soltarConsumible() {
        if (Math.random() <= this.probabilidadDrop) {
            this.escena.soltarConsumible(this.x, this.y);
        }
    }

    public void mover() {
        if (this.embistiendo) {
            moverEmbestida();
        } else if (this.yendoAlCentro) {
            moverAlCentro();
        } else if (!this.golpeandoPiso && this.rocasPendientes == 0 && this.invulnerable) {
            // Mientras esta vulnerable (despues de embestir) se queda quieto para que se le pueda pegar.
            caminarAleatoriamente();
        }
        actualizarSprite();
        notificarCambio();
    }

    public void atacar(Link l) {
        if (estaAtacando()) {
            return;
        }

        if (this.modoAtaque == 0) {
            embestir(l);
        } else if (this.modoAtaque == 1) {
            lanzarRocas(l);
        } else {
            avalancha();
        }

        this.modoAtaque = (this.modoAtaque + 1) % CANTIDAD_MODOS_ATAQUE;
        notificarCambio();
    }

    protected boolean estaAtacando() {
        return this.embistiendo || this.yendoAlCentro || this.golpeandoPiso || this.rocasPendientes > 0;
    }

    public void embestir(Link l) {
        this.embistiendo = true;
        this.invulnerable = true;
        this.contadorVulnerabilidad = 0;
        this.contadorEmbestida = 0;
        this.direccionX = Integer.signum(l.getX() - this.x);
        this.direccionY = Integer.signum(l.getY() - this.y);

        if (this.direccionX == 0 && this.direccionY == 0) {
            this.direccionX = 1;
        }
        GestorSonido.reproducir(Sonido.getBump());
        notificarCambio();
    }

    protected void moverEmbestida() {
        int nuevaX = x + direccionX * VELOCIDAD_EMBESTIDA;
        int nuevaY = y + direccionY * VELOCIDAD_EMBESTIDA;
        this.contadorEmbestida++;
        if (!intentarMoverA(nuevaX, nuevaY)
                && !(direccionX != 0 && intentarMoverA(nuevaX, y))
                && !(direccionY != 0 && intentarMoverA(x, nuevaY))) {
            terminarEmbestida();
            return;
        }
        if (this.contadorEmbestida >= DURACION_MAXIMA_EMBESTIDA) {
            terminarEmbestida();
        }
    }

    protected void terminarEmbestida() {
        this.embistiendo = false;
        this.invulnerable = false;
        this.contadorVulnerabilidad = 0;
        GestorSonido.reproducir(Sonido.getBump());
        elegirDireccion();
    }

    protected void actualizarVulnerabilidad() {
        if (!this.invulnerable) {
            this.contadorVulnerabilidad++;
            if (this.contadorVulnerabilidad >= DURACION_VULNERABILIDAD) {
                this.invulnerable = true;
                this.contadorVulnerabilidad = 0;
            }
        }
    }

    public void lanzarRocas(Link l) {
        float deltaX = l.getX() - this.x;
        float deltaY = l.getY() - this.y;
        float distancia = (float) Math.sqrt(deltaX * deltaX + deltaY * deltaY);

        this.direccionRocasX = (distancia != 0) ? (deltaX / distancia) : 0;
        this.direccionRocasY = (distancia != 0) ? (deltaY / distancia) : 1;
        this.rocasPendientes = CANTIDAD_ROCAS_LANZADAS;
        this.contadorLanzamiento = INTERVALO_ENTRE_ROCAS;

        notificarCambio();
    }

    protected void lanzarSiguienteRoca() {
        this.contadorLanzamiento++;
        if (this.contadorLanzamiento < INTERVALO_ENTRE_ROCAS) {
            return;
        }
        this.contadorLanzamiento = 0;
        this.rocasPendientes--;
        int origenX = this.x + (TAMANIO_HITBOX_JEFE - TAMANIO) / 2;
        int origenY = this.y + (TAMANIO_HITBOX_JEFE - TAMANIO) / 2;
        agregarAEscena(crearRoca(origenX, origenY, this.direccionRocasX, this.direccionRocasY));
    }

    public void avalancha() {
        this.yendoAlCentro = true;
        notificarCambio();
    }

    protected void moverAlCentro() {
        int pasoX = Math.max(-velocidad * 2, Math.min(velocidad * 2, CENTRO_X - x));
        int pasoY = Math.max(-velocidad * 2, Math.min(velocidad * 2, CENTRO_Y - y));
        int nuevaX = x + pasoX;
        int nuevaY = y + pasoY;
        if (!intentarMoverA(nuevaX, nuevaY)) {
            intentarMoverA(CENTRO_X, CENTRO_Y);
        }
        if (x == CENTRO_X && y == CENTRO_Y) {
            this.yendoAlCentro = false;
            this.golpeandoPiso = true;
            this.contadorGolpePiso = 0;
        }
    }

    protected void golpearPiso() {
        this.contadorGolpePiso++;
        if (this.contadorGolpePiso >= DURACION_GOLPE_PISO) {
            GestorSonido.reproducir(Sonido.getBump());
            this.golpeandoPiso = false;
            dejarCaerRocas();
        }
    }

    protected void dejarCaerRocas() {
        int cantidadRocas = (int) (Math.random() * (ROCAS_AVALANCHA_MAX - ROCAS_AVALANCHA_MIN + 1)) + ROCAS_AVALANCHA_MIN;

        // Las rocas caen desde la primera fila libre, entre las paredes laterales.
        int minimoX = Escena.getTamanioCelda();
        int rangoX = ANCHO_ESCENA - 3 * Escena.getTamanioCelda();
        for (int i = 0; i < cantidadRocas; i++) {
            int posicionX = minimoX + (int) (Math.random() * rangoX);
            agregarAEscena(crearRoca(posicionX, Escena.getTamanioCelda(), 0, 1));
        }

        notificarCambio();
    }

    protected Proyectil crearRoca(int x, int y, float dirX, float dirY) {
        return this.fabricaEntidades.crearRocaLanzada(x, y, dirX, dirY, VELOCIDAD_ROCAS, this.danio);
    }

    protected void agregarAEscena(Entidad entidad) {
        this.escena.agregarEntidad(entidad);
    }

    protected void caminarAleatoriamente() {
        this.contadorDireccion++;
        if (this.contadorDireccion >= INTERVALO_CAMBIO_DIRECCION) {
            this.contadorDireccion = 0;
            elegirDireccion();
        }

        int nuevaX = x + direccionX * velocidad;
        int nuevaY = y + direccionY * velocidad;
        if (!intentarMoverA(nuevaX, nuevaY)) {
            elegirDireccion();
        }
    }

    @Override
    public void reaccionarABloqueo() {
        if (embistiendo) {
            terminarEmbestida();
        } else {
            elegirDireccion();
        }
    }

    protected void elegirDireccion() {
        int direccion = (int) (Math.random() * 4);

        if (direccion == 0) {
            this.direccionX = 0;
            this.direccionY = -1;
        } else if (direccion == 1) {
            this.direccionX = 0;
            this.direccionY = 1;
        } else if (direccion == 2) {
            this.direccionX = -1;
            this.direccionY = 0;
        } else {
            this.direccionX = 1;
            this.direccionY = 0;
        }
    }

    protected void actualizarSprite() {
        int estado;
        if (this.ticksGolpeado > 0) {
            estado = SPRITE_GOLPEADO;
        } else if (this.embistiendo) {
            estado = SPRITE_EMBESTIDA;
        } else if (this.golpeandoPiso) {
            estado = SPRITE_GOLPE_PISO;
        } else if (this.rocasPendientes > 0) {
            estado = SPRITE_LANZAR_ROCAS;
        } else if (!this.invulnerable) {
            estado = SPRITE_VULNERABLE;
        } else {
            estado = SPRITE_CAMINAR;
        }
        sprite.setEstadoActual(estado);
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
