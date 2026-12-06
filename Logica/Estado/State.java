package Logica.Estado;

import Logica.Entidades.Link;

public abstract class State {
    protected final Link link;

    public State(Link link) {
        this.link = link;
    }

    public void recibirAtaque(float danio) {
        link.recibirDanio(danio);
    }

    public boolean protege() {
        return false;
    }
}
