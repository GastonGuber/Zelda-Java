package GUI.Controladores;

import java.awt.event.KeyEvent;

import Logica.Entidades.Link;

public class ControladorLink implements ControladorJuego {

    protected Link link;
    private boolean tabPresionada = false;

    public ControladorLink() {
    }

    public ControladorLink(Link link) {
        controlar(link);
    }

    @Override
    public void controlar(Link link) {
        this.link = link;
    }

    @Override
    public void keyPressed(KeyEvent evento) {
        int tecla = evento.getKeyCode();

        // Movimiento
        Link.Direccion direccion = obtenerDireccion(tecla);

        if (direccion != null) {
            link.presionarDireccion(direccion);
        }

        // Uso de espada
        if (tecla == KeyEvent.VK_A) {
            link.presionarEspada();
        }

        // Uso de escudo
        if (tecla == KeyEvent.VK_S) {
            link.presionarEscudo();
        }

        // Cambio de objeto equipado
        if (tecla == KeyEvent.VK_TAB && !tabPresionada) {
            link.cambiarObjetoEquipado();
            tabPresionada = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent evento) {
        int tecla = evento.getKeyCode();

        if (tecla == KeyEvent.VK_TAB) {
            tabPresionada = false;
        }

        // Detener movimiento
        Link.Direccion direccion = obtenerDireccion(tecla);

        if (direccion != null) {
            link.soltarDireccion(direccion);
        }

        // Finalizar uso de espada
        if (tecla == KeyEvent.VK_A) {
            link.soltarEspada();
        }

        // Finalizar uso de escudo
        if (tecla == KeyEvent.VK_S) {
            link.soltarEscudo();
        }
    }

    @Override
    public void keyTyped(KeyEvent evento) {
    }

    protected Link.Direccion obtenerDireccion(int codigoTecla) {
        switch (codigoTecla) {
            case KeyEvent.VK_UP:
                return Link.Direccion.ARRIBA;
            case KeyEvent.VK_DOWN:
                return Link.Direccion.ABAJO;
            case KeyEvent.VK_LEFT:
                return Link.Direccion.IZQUIERDA;
            case KeyEvent.VK_RIGHT:
                return Link.Direccion.DERECHA;
            default:
                return null;
        }
    }
}
