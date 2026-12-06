package Logica.Entidades;

import java.util.EnumSet;

import Logica.Colisiones.Colisionable;
import Logica.Colisiones.Hitbox;
import Logica.Entidades.PowerUps.PowerUp;
import Logica.Entidades.ObjetoEquipable.Espada;
import Logica.Entidades.ObjetoEquipable.Escudo;
import Logica.Entidades.ObjetoEquipable.ObjetoEquipable;
import Logica.Estado.State;
import Logica.Estado.SinEscudo;
import Sonidos.GestorSonido; 
import Sonidos.Sonido;

public class Link extends Entidad {
	private static final int PASO_MOVIMIENTO = 2;
	private static final int VIDAS_INICIALES = 3;
	private static final int ENEMIGOS_PARA_BELLOTA = 4;
	private static final long PERIODO_MOVIMIENTO_MS = 10L;
	private static final long PERIODO_FOTOGRAMA_MS = 150L;
	private static final long INVULNERABILIDAD_MS = 1000L;
	private static final long PERIODO_PARPADEO_MS = 100L;
	private static final long DURACION_ATAQUE_MS = 250L;
	private static final long DURACION_GIRO_MS = 400L;
	private static final long TIEMPO_CARGA_MS = 3000L;
	private static final long PERIODO_DESTELLO_CARGA_MS = 120L;
	private static final long DURACION_FOTOGRAMA_CAIDA_MS = 150L;
	private static final long DURACION_FOTOGRAMA_MUERTE_MS = 120L;
	private static final int FOTOGRAMAS_CAIDA = 3;
	private static final int FOTOGRAMAS_MUERTE = 6;
	private static final int FOTOGRAMAS_GIRO = 8;

	// Estados del sprite de Link (las imagenes se cargan en FabricaSprites.crearSpriteLink()).
	// Los que dependen de la direccion se suman con indiceDireccion(): derecha, izquierda, arriba, abajo.
	private static final int SPRITE_CAMINAR = 1;
	private static final int SPRITE_GOLPEADO = 9;
	private static final int SPRITE_PASTO = 10;
	private static final int SPRITE_ESCUDO = 20;
	private static final int SPRITE_ESCUDO_ALZADO = 30;
	private static final int SPRITE_ESPADA = 40;
	private static final int SPRITE_CARGANDO = 50;
	private static final int SPRITE_GIRO = 70;
	private static final int SPRITE_GIRO_IZQUIERDA = 80;
	private static final int SPRITE_CAIDA = 90;
	private static final int SPRITE_MUERTE = 95;

	public enum Direccion {
		ARRIBA, ABAJO, IZQUIERDA, DERECHA
	}

	protected int vidas;
	protected float corazones;
	protected float vidaMaxima;
	protected int rupias;
	protected int puntaje;
	protected int fragmentosCorazon;
	protected int golpesProtegidos;
	protected int enemigosSeguidos;
	protected int fotogramaMovimiento;
	protected long ultimoCambioFotograma;
	protected Direccion mirando;
	protected EnumSet<Direccion> direccionesPresionadas;
	protected long ultimoMovimiento;
	protected int puntoReaparicionX;
	protected int puntoReaparicionY;
	protected float factorVelocidad;
	protected boolean pisoPastoEsteTick;
	protected boolean pisandoPasto;
	protected long ultimoGolpe;
	protected long ultimoAtaque;
	protected boolean ultimoAtaqueCargado;
	protected long inicioCarga;
	protected boolean cayendo;
	protected long inicioCaida;
	protected float danioCaida;
	protected boolean muriendo;
	protected long inicioMuerte;
	protected boolean sinVidas;
	protected boolean vueltaAlInicioPendiente;
	protected Runnable alRecibirDanio;
	protected Espada espada;
	protected Escudo escudo;
	protected ObjetoEquipable objetoEnUso;
	protected ObjetoEquipable objetoEquipado;
	protected State estadoDefensa;
	protected boolean resolviendoContacto;

	public Link(int x, int y) {
		super(x, y);
		vidas = VIDAS_INICIALES;
		corazones = 3;
		vidaMaxima = 3;
		rupias = 0;
		puntaje = 0;
		fragmentosCorazon = 0;
		golpesProtegidos = 0;
		mirando = Direccion.DERECHA;
		direccionesPresionadas = EnumSet.noneOf(Direccion.class);
		puntoReaparicionX = x;
		puntoReaparicionY = y;
		factorVelocidad = 1;
		ultimoGolpe = 0;
		ultimoAtaque = 0;
		escudo = new Escudo();
		espada = null;
		objetoEquipado = escudo;
		estadoDefensa = new SinEscudo(this);
	}

	public synchronized void presionarDireccion(Direccion direccion) {
		if (direccionesPresionadas.add(direccion) && direccionesPresionadas.size() == 1) {
			ultimoMovimiento = 0;
		}
	}

	public synchronized void soltarDireccion(Direccion direccion) {
		direccionesPresionadas.remove(direccion);
	}

	public synchronized void actualizarMovimiento() {
		if (direccionesPresionadas.isEmpty() || estaInmovilizado()) {
			return;
		}
		long ahora = System.currentTimeMillis();
		if (ahora - ultimoMovimiento < PERIODO_MOVIMIENTO_MS) {
			return;
		}

		int paso = Math.max(1, (int) (PASO_MOVIMIENTO * factorVelocidad));
		factorVelocidad = 1;
		int desplazamientoX = 0;
		int desplazamientoY = 0;
		if (direccionesPresionadas.contains(Direccion.IZQUIERDA)) {
			desplazamientoX -= paso;
		}
		if (direccionesPresionadas.contains(Direccion.DERECHA)) {
			desplazamientoX += paso;
		}
		if (direccionesPresionadas.contains(Direccion.ARRIBA)) {
			desplazamientoY -= paso;
		}
		if (direccionesPresionadas.contains(Direccion.ABAJO)) {
			desplazamientoY += paso;
		}
		if (desplazamientoX != 0 || desplazamientoY != 0) {
			mover(desplazamientoX, desplazamientoY);
		}
		ultimoMovimiento = ahora;
	}

	public void mover(int x, int y) {
		int nuevaX = this.x + x;
		int nuevaY = this.y + y;
		nuevaX = Math.max(0, Math.min(nuevaX, escena.getLimiteX()));
		nuevaY = Math.max(0, Math.min(nuevaY, escena.getLimiteY()));
		if (escena.contienePosicion(nuevaX, nuevaY)) {
			long ahora = System.currentTimeMillis();
			if (ahora - ultimoCambioFotograma >= PERIODO_FOTOGRAMA_MS) {
				fotogramaMovimiento++;
				ultimoCambioFotograma = ahora;
			}
			if (x < 0) {
				mirando = Direccion.IZQUIERDA;
			} else if (x > 0) {
				mirando = Direccion.DERECHA;
			} else if (y < 0) {
				mirando = Direccion.ARRIBA;
			} else if (y > 0) {
				mirando = Direccion.ABAJO;
			}
			xAnterior = this.x;
			yAnterior = this.y;
			setPosicion(nuevaX, nuevaY);
			escena.resolverChoquesIniciadosPor(this);
		}
	}

	protected boolean estaInmovilizado() {
		return cayendo || muriendo;
	}

	public void actualizar() {
		pisandoPasto = pisoPastoEsteTick;
		pisoPastoEsteTick = false;
		actualizarMovimiento();
		actualizarCaida();
		actualizarMuerte();
		actualizarSprite();
	}

	protected void actualizarSprite() {
		long ahora = System.currentTimeMillis();
		int direccion = indiceDireccion(mirando);
		int paso = fotogramaMovimiento % 2;
		int estado;
		if (cayendo) {
			estado = SPRITE_CAIDA + (int) Math.min(FOTOGRAMAS_CAIDA - 1,
					(ahora - inicioCaida) / DURACION_FOTOGRAMA_CAIDA_MS);
		} else if (muriendo) {
			estado = SPRITE_MUERTE + (int) Math.min(FOTOGRAMAS_MUERTE - 1,
					(ahora - inicioMuerte) / DURACION_FOTOGRAMA_MUERTE_MS);
		} else if (esInvulnerable() && ((ahora - ultimoGolpe) / PERIODO_PARPADEO_MS) % 2 == 0) {
			estado = SPRITE_GOLPEADO;
		} else if (ultimoAtaqueCargado && ahora - ultimoAtaque < DURACION_GIRO_MS) {
			int inicio = mirando == Direccion.IZQUIERDA ? SPRITE_GIRO_IZQUIERDA : SPRITE_GIRO;
			estado = inicio + (int) Math.min(FOTOGRAMAS_GIRO - 1,
					(ahora - ultimoAtaque) * FOTOGRAMAS_GIRO / DURACION_GIRO_MS);
		} else if (!ultimoAtaqueCargado && ahora - ultimoAtaque < DURACION_ATAQUE_MS) {
			estado = SPRITE_ESPADA + direccion * 2 + (ahora - ultimoAtaque < DURACION_ATAQUE_MS / 2 ? 0 : 1);
		} else if (estaCargandoEspada()) {
			int fotograma = paso;
			if (ahora - inicioCarga >= TIEMPO_CARGA_MS) {
				fotograma = 2 + (int) ((ahora / PERIODO_DESTELLO_CARGA_MS) % 2);
			}
			estado = SPRITE_CARGANDO + direccion * 4 + fotograma;
		} else if (tieneEscudoActivo()) {
			estado = SPRITE_ESCUDO_ALZADO + direccion;
		} else if (pisandoPasto) {
			estado = SPRITE_PASTO + direccion * 2 + paso;
		} else if (objetoEquipado == escudo) {
			estado = SPRITE_ESCUDO + direccion * 2 + paso;
		} else {
			estado = SPRITE_CAMINAR + direccion * 2 + paso;
		}
		if (sprite.getEstadoActual() != estado) {
			sprite.setEstadoActual(estado);
			notificarCambio();
		}
	}

	protected int indiceDireccion(Direccion direccion) {
		switch (direccion) {
			case IZQUIERDA:
				return 1;
			case ARRIBA:
				return 2;
			case ABAJO:
				return 3;
			default:
				return 0;
		}
	}

	protected boolean estaCargandoEspada() {
		return espada != null && objetoEnUso == espada;
	}

	public void caerAlVacio(float danio) {
		if (cayendo || muriendo) {
			return;
		}
		cayendo = true;
		inicioCaida = System.currentTimeMillis();
		danioCaida = danio;
	}

	protected void actualizarCaida() {
		if (cayendo && System.currentTimeMillis() - inicioCaida
				>= FOTOGRAMAS_CAIDA * DURACION_FOTOGRAMA_CAIDA_MS) {
			cayendo = false;
			volverAlSpawn();
			recibirDanio(danioCaida);
		}
	}

	protected void actualizarMuerte() {
		if (muriendo && System.currentTimeMillis() - inicioMuerte
				>= FOTOGRAMAS_MUERTE * DURACION_FOTOGRAMA_MUERTE_MS) {
			muriendo = false;
			if (sinVidas) {
				sinVidas = false;
				vueltaAlInicioPendiente = true;
			}
			ultimoGolpe = System.currentTimeMillis();
		}
	}

	public boolean consumirVueltaAlInicio() {
		boolean pendiente = vueltaAlInicioPendiente;
		vueltaAlInicioPendiente = false;
		return pendiente;
	}

	@Override
	public void chocar(Colisionable colisionable) {
		colisionable.afectar(this);
	}

	// Empuja a Link fuera del enemigo sin pisar xAnterior/yAnterior (ubicar lo haria).
	// Puede dejarlo en el borde (puerta) para el cambio de escena; las paredes las
	// corrige el Visitor de roca/agua al resolver choques despues.
	public void separarDeHitbox(Hitbox enemigo) {
		Hitbox cuerpo = getHitbox();
		int margenX = cuerpo.getX() - getX();
		int margenY = cuerpo.getY() - getY();
		int maxX = getEscena().getLimiteX();
		int maxY = getEscena().getLimiteY();
		int[][] candidatos = {
			{enemigo.getX() - cuerpo.getAncho() - margenX, getY()},
			{enemigo.getX() + enemigo.getAncho() - margenX, getY()},
			{getX(), enemigo.getY() - cuerpo.getAlto() - margenY},
			{getX(), enemigo.getY() + enemigo.getAlto() - margenY}
		};
		long menorDistancia = Long.MAX_VALUE;
		int mejorX = getX();
		int mejorY = getY();
		for (int[] candidato : candidatos) {
			int destinoX = Math.max(0, Math.min(candidato[0], maxX));
			int destinoY = Math.max(0, Math.min(candidato[1], maxY));
			Hitbox destino = new Hitbox(destinoX + margenX, destinoY + margenY,
					cuerpo.getAncho(), cuerpo.getAlto());
			if (destino.intersectaCon(enemigo)) {
				continue;
			}
			long deltaX = (long) destinoX - getX();
			long deltaY = (long) destinoY - getY();
			long distancia = deltaX * deltaX + deltaY * deltaY;
			if (distancia < menorDistancia) {
				menorDistancia = distancia;
				mejorX = destinoX;
				mejorY = destinoY;
			}
		}
		if (menorDistancia != Long.MAX_VALUE) {
			setPosicion(mejorX, mejorY);
		}
	}

	public boolean esInvulnerable() {
		return cayendo || muriendo || System.currentTimeMillis() - ultimoGolpe < INVULNERABILIDAD_MS;
	}

	public void retroceder() {
		revertirPosicion();
	}

	public boolean estaResolviendoContacto() {
		return resolviendoContacto;
	}

	public void setResolviendoContacto(boolean resolviendoContacto) {
		this.resolviendoContacto = resolviendoContacto;
	}

	public void reducirVelocidad(float factor) {
		factorVelocidad = factor;
		pisoPastoEsteTick = true;
	}

	public void volverAlSpawn() {
		ubicar(puntoReaparicionX, puntoReaparicionY);
	}

	public void establecerPuntoReaparicion(int x, int y) {
		puntoReaparicionX = x;
		puntoReaparicionY = y;
	}

	public void ubicar(int x, int y) {
		xAnterior = x;
		yAnterior = y;
		setPosicion(x, y);
	}

	public void getPower(PowerUp powerUp) {
		powerUp.aplicarEfecto(this);
		sumarPuntaje(powerUp.getPuntaje());
	}

	public void recibirAtaque(float danio) {
		estadoDefensa.recibirAtaque(danio);
	}

	public void recibirDanio(float cantidad) {
		if (esInvulnerable() || cantidad <= 0) {
			return;
		}

		corazones -= aplicarProteccionBellota(cantidad);
		enemigosSeguidos = 0;
		GestorSonido.reproducirSuperpuesto(Sonido.getClank());
		ultimoGolpe = System.currentTimeMillis();

		if (corazones <= 0) {
			perderVida();
			GestorSonido.reproducir(Sonido.getDeath());
		}

		actualizarSonidoHPLow();
		notificarCambio();
		alRecibirDanio.run();
	}

	public void setAlRecibirDanio(Runnable alRecibirDanio) {
		this.alRecibirDanio = alRecibirDanio;
	}

	public void recuperarVida(float cantidad) {
		corazones = Math.min(corazones + cantidad, vidaMaxima);
		actualizarSonidoHPLow();
		notificarCambio();
	}

	public void agregarRupias(int cantidad) {
		rupias += cantidad;
		notificarCambio();
	}

	public void sumarPuntaje(int puntos) {
		puntaje += puntos;
		notificarCambio();
	}

	public void agregarFragmentoCorazon() {
		fragmentosCorazon++;
		if (fragmentosCorazon == 4) {
			fragmentosCorazon = 0;
			vidaMaxima++;
			corazones++;
		}
		notificarCambio();
	}

	// Cuenta los enemigos derrotados seguidos sin recibir danio. Devuelve true al llegar a 4
	// (ahi aparece una bellota) y vuelve a empezar la cuenta.
	public boolean contarEnemigoDerrotado() {
		enemigosSeguidos++;
		if (enemigosSeguidos >= ENEMIGOS_PARA_BELLOTA) {
			enemigosSeguidos = 0;
			return true;
		}
		return false;
	}

	public void activarProteccionBellota() {
		golpesProtegidos = 3;
		notificarCambio();
	}

	public int getVidas() {
		return vidas;
	}

	public float getCorazones() {
		return corazones;
	}

	public float getVidaMaxima() {
		return vidaMaxima;
	}

	public int getRupias() {
		return rupias;
	}

	public int getPuntaje() {
		return puntaje;
	}

	public int getFragmentosCorazon() {
		return fragmentosCorazon;
	}

	public int getGolpesProtegidos() {
		return golpesProtegidos;
	}

	protected float aplicarProteccionBellota(float cantidad) {
		if (golpesProtegidos == 0) {
			return cantidad;
		}
		golpesProtegidos--;
		return Math.min(cantidad, 0.5f);
	}

	protected void perderVida() {
		vidas--;
		corazones = vidaMaxima;
		muriendo = true;
		inicioMuerte = System.currentTimeMillis();
		if (vidas <= 0) {
			GestorSonido.detenerLoopHpLow();
			vidas = VIDAS_INICIALES;
			puntaje = 0;
			sinVidas = true;
		}
	}

	public void equipar(ObjetoEquipable objeto) {
		if (objetoEnUso != null) {
			objetoEnUso.dejarDeUsar(this);
			objetoEnUso = null;
		}

		objetoEquipado = objeto;
		notificarCambio();
	}

	public void obtenerEspada() {
		if (espada == null) {
			espada = new Espada();
			notificarCambio();
		}
	}

	public void cambiarObjetoEquipado() {
		if (objetoEquipado == escudo) {
			if (espada != null) {
				equipar(espada);
			}
		} else {
			equipar(escudo);
		}
	}

	public void presionarEspada() {
		if (estaInmovilizado() || objetoEnUso != null) {
			return;
		}
		if (espada == null) {
			GestorSonido.reproducir(Sonido.getError());
			return;
		}
		if (objetoEquipado != espada) {
			equipar(espada);
		}
		objetoEnUso = espada;
		inicioCarga = System.currentTimeMillis();
		espada.usar(this);
	}

	public void soltarEspada() {
		if (espada != null && objetoEnUso == espada) {
			objetoEnUso = null;
			espada.dejarDeUsar(this);
		}
	}

	public void presionarEscudo() {
		if (objetoEnUso != null || estaInmovilizado()) {
			return;
		}
		if (objetoEquipado != escudo) {
			equipar(escudo);
		}
		objetoEnUso = escudo;
		escudo.usar(this);
	}

	public void soltarEscudo() {
		if (objetoEnUso == escudo) {
			escudo.dejarDeUsar(this);
			objetoEnUso = null;
		}
	}

	public ObjetoEquipable getObjetoEquipado() {
		return objetoEquipado;
	}

	public boolean tieneEspada() {
		return espada != null;
	}

	public State getEstado() {
		return estadoDefensa;
	}

	public boolean tieneEscudoActivo() {
		return estadoDefensa.protege();
	}

	public void setEscudoActivo(boolean activo) {
		if (activo == tieneEscudoActivo()) {
			return;
		}
		estadoDefensa = activo ? new Logica.Estado.Escudo(this) : new SinEscudo(this);
		notificarCambio();
	}

	public void atacar(boolean cargado) {
		GestorSonido.reproducir(Math.random() < 0.5 ? Sonido.getSword1() : Sonido.getSword2());
		ultimoAtaque = System.currentTimeMillis();
		ultimoAtaqueCargado = cargado;

		Hitbox hitboxAtaque = cargado ? crearHitboxGiro() : crearHitboxAtaque();

		for (Entidad entidad : escena.obtenerEntidadesEn(hitboxAtaque)) {
			if (entidad == this) {
				continue;
			}

			entidad.recibirImpacto();

			if (cargado && !entidad.estaDestruido()) {
				entidad.recibirImpacto();
			}
			if (entidad.estaDestruido()) {
				sumarPuntaje(entidad.getPuntaje());
			}
		}
	}

	protected Hitbox crearHitboxAtaque() {
		int ataqueX = x;
		int ataqueY = y;

		switch (mirando) {
			case ARRIBA:
				ataqueY -= TAMANIO;
				break;
			case ABAJO:
				ataqueY += TAMANIO;
				break;
			case IZQUIERDA:
				ataqueX -= TAMANIO;
				break;
			default:
				ataqueX += TAMANIO;
				break;
		}

		return new Hitbox(ataqueX, ataqueY, TAMANIO, TAMANIO);
	}

	protected Hitbox crearHitboxGiro() {
		return new Hitbox(x - TAMANIO, y - TAMANIO, 3 * TAMANIO, 3 * TAMANIO);
	}

	public Espada getEspada() {
		return espada;
	}

	public Escudo getEscudo() {
		return escudo;
	}

	private void actualizarSonidoHPLow() {
    if (muriendo || sinVidas) {
        GestorSonido.detenerLoopHpLow();
        return;
    }
    if (corazones > 0 && corazones <= 1.0f) {
        GestorSonido.iniciarLoopHpLow();
    } else {
        GestorSonido.detenerLoopHpLow();
    }
}

	public static int getSpriteCaminar() {
		return SPRITE_CAMINAR;
	}

	public static int getSpriteGolpeado() {
		return SPRITE_GOLPEADO;
	}

	public static int getSpritePasto() {
		return SPRITE_PASTO;
	}

	public static int getSpriteEscudo() {
		return SPRITE_ESCUDO;
	}

	public static int getSpriteEscudoAlzado() {
		return SPRITE_ESCUDO_ALZADO;
	}

	public static int getSpriteEspada() {
		return SPRITE_ESPADA;
	}

	public static int getSpriteCargando() {
		return SPRITE_CARGANDO;
	}

	public static int getSpriteGiro() {
		return SPRITE_GIRO;
	}

	public static int getSpriteGiroIzquierda() {
		return SPRITE_GIRO_IZQUIERDA;
	}

	public static int getSpriteCaida() {
		return SPRITE_CAIDA;
	}

	public static int getSpriteMuerte() {
		return SPRITE_MUERTE;
	}
}
