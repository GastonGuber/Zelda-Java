package Logica.Entidades.ObjetoEquipable;

import Logica.Entidades.Link;

public class Espada implements ObjetoEquipable {

    private static final long TIEMPO_ATAQUE_CARGADO = 3000L;

    private long inicioAtaque;
    private boolean atacando;

    public Espada() {
        inicioAtaque = 0;
        atacando = false;
    }

    @Override
    public void usar(Link link) {
        if (atacando) {
            return;
        }

        inicioAtaque = System.currentTimeMillis();
        atacando = true;
    }

    @Override
    public void dejarDeUsar(Link link) {
        if (!atacando) {
            return;
        }

        long duracion = System.currentTimeMillis() - inicioAtaque;

        if (duracion >= TIEMPO_ATAQUE_CARGADO) {
            ataqueRecargado(link);
        } else {
            ataqueNormal(link);
        }

        atacando = false;
    }

    protected void ataqueNormal(Link link) {
        link.atacar(false);
    }

    public void ataqueRecargado(Link link) {
        link.atacar(true);
    }

    @Override
    public String getNombre() {
        return "Espada";
    }
}
