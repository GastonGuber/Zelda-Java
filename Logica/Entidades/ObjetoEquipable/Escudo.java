package Logica.Entidades.ObjetoEquipable;

import Logica.Entidades.Link;

public class Escudo implements ObjetoEquipable {

    @Override
    public void usar(Link link) {
        link.setEscudoActivo(true);
    }

    @Override
    public void dejarDeUsar(Link link) {
        link.setEscudoActivo(false);
    }

    @Override
    public String getNombre() {
        return "Escudo";
    }
}
