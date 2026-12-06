package Logica.Estado;

import Logica.Entidades.Link;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

public class Escudo extends State {

    public Escudo(Link link) {
        super(link);
    }

    @Override
    public void recibirAtaque(float danio) {
        GestorSonido.reproducir(Sonido.getShield());
    }

    @Override
    public boolean protege() {
        return true;
    }
}
