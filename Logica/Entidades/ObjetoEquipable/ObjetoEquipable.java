package Logica.Entidades.ObjetoEquipable;

import Logica.Entidades.Link;

public interface ObjetoEquipable {
    void usar(Link portador);
    void dejarDeUsar(Link portador);
    String getNombre();
}
