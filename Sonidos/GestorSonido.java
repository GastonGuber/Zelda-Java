package Sonidos;

import java.io.BufferedInputStream;
import java.net.URL;
import java.util.Map;
import java.util.HashMap;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;

public final class GestorSonido {

    private static final Map<String, Clip> cache = new HashMap<String, Clip>();
    private static Clip loopHpLow;
    // Subcarpeta del dominio elegido (por ejemplo "alternativo"). Si un sonido no esta ahi,
    // se usa el de la carpeta base.
    private static String carpetaDominio = "";

    private GestorSonido() {}

    public static void setCarpetaDominio(String carpeta) {
        carpetaDominio = carpeta == null ? "" : carpeta;
    }

    private static String resolver(String ruta) {
        if (carpetaDominio.isEmpty() || !ruta.startsWith(Sonido.getRutaBase())) {
            return ruta;
        }
        String alternativa = Sonido.getRutaBase() + carpetaDominio + "/" + ruta.substring(Sonido.getRutaBase().length());
        if (GestorSonido.class.getClassLoader().getResource(alternativa) != null) {
            return alternativa;
        }
        return ruta;
    }

    public static void reproducir(String ruta) {
        try {
            Clip clip = obtenerClip(ruta);
            if (clip == null) return;
            if (clip.isRunning()) clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception e) {
            System.err.println("No se pudo reproducir sonido: " + ruta + " - " + e.getMessage());
        }
    }

    public static void reproducirSuperpuesto(String ruta) {
        try {
            Clip clip = crearClip(ruta);
            if (clip == null) return;
            clip.addLineListener(new LineListener() {
                public void update(LineEvent event) {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                }
            });
            clip.start();
        } catch (Exception e) {
            System.err.println("No se pudo reproducir sonido: " + ruta + " - " + e.getMessage());
        }
    }

    public static void detener(String ruta) {
        Clip clip = cache.get(resolver(ruta));
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.setFramePosition(0);
        }
    }

    // pitido de vida baja en loop
    public static void iniciarLoopHpLow() {
        detenerLoopHpLow();
        try {
            loopHpLow = crearClip(Sonido.getHpLow());
            if (loopHpLow != null) {
                loopHpLow.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (Exception e) {
            System.err.println("No se pudo iniciar HP Low: " + e.getMessage());
        }
    }

    public static void detenerLoopHpLow() {
        if (loopHpLow != null) {
            loopHpLow.stop();
            loopHpLow.close();
            loopHpLow = null;
        }
    }

    private static Clip obtenerClip(String rutaPedida) {
        String ruta = resolver(rutaPedida);
        Clip clip = cache.get(ruta);
        if (clip != null) return clip;
        clip = crearClip(ruta);
        if (clip != null) cache.put(ruta, clip);
        return clip;
    }

    private static Clip crearClip(String rutaPedida) {
        String ruta = resolver(rutaPedida);
        try {
            URL recurso = GestorSonido.class.getClassLoader().getResource(ruta);
            if (recurso == null) {
                System.err.println("No se encontro el sonido: " + ruta);
                return null;
            }
            AudioInputStream flujo = AudioSystem.getAudioInputStream(new BufferedInputStream(recurso.openStream()));
            Clip clip = AudioSystem.getClip();
            clip.open(flujo);
            return clip;
        } catch (Exception e) {
            System.err.println("Error cargando sonido " + ruta + ": " + e.getMessage());
            return null;
        }
    }
}