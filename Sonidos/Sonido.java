package Sonidos;

public final class Sonido {

    private Sonido() {}

    private static final String RUTA_BASE = "sonidos/";

    // Link
    private static final String SHIELD = RUTA_BASE + "Shield.wav";
    private static final String CLANK = RUTA_BASE + "Clank.wav";
    private static final String DEATH = RUTA_BASE + "Death.wav";
    private static final String HP_LOW = RUTA_BASE + "HP Low.wav";
    private static final String BUMP = RUTA_BASE + "Bump.wav";
    private static final String GRASS_CUT = RUTA_BASE + "Grass Cut.wav"; 
    private static final String SWORD_1 = RUTA_BASE + "Sword 1.wav";
    private static final String SWORD_2 = RUTA_BASE + "Sword 2.wav";

    // Enemigos
    private static final String ENEMY_HIT = RUTA_BASE + "Enemy Hit.wav";
    private static final String ENEMY_KILL = RUTA_BASE + "Enemy Kill.wav";
    private static final String SPIKE_PUSH = RUTA_BASE + "Spike Push.wav";
    //private static final String ARROWS_MOVING_SPIKE = RUTA_BASE + "Arrows - Moving Spike.wav";
    private static final String STAFF_VIRE_BEAM = RUTA_BASE + "Staff - Vire Beam.wav";
    //private static final String ZAP = RUTA_BASE + "Zap.wav";
    private static final String PAIRODD_TELEPORT = RUTA_BASE + "Pairodd Teleport.wav";
    //private static final String DUNGEON_TELEPORTING = RUTA_BASE + "Dungeon Teleporting.wav";
    private static final String POKE_1 = RUTA_BASE + "Poke 1.wav";
    private static final String POKE_2 = RUTA_BASE + "Poke 2.wav";

    // Items / HUD / Menú
    private static final String ITEM_FOUND_IMPORTANT = RUTA_BASE + "Item Found (Important).wav";
    //private static final String TREASURE_GET_BIG = RUTA_BASE + "Treasure Get (Big).wav";
    private static final String ITEM_GET = RUTA_BASE + "Item get.wav";
    //private static final String TREASURE_GET_SMALL = RUTA_BASE + "Treasure Get (Small).wav";
    private static final String MENU_SELECT = RUTA_BASE + "Menu Select.wav";
    private static final String MENU_PICK = RUTA_BASE + "Menu Pick.wav";
    //private static final String PAUSE_OPEN = RUTA_BASE + "Pause Menu Open.wav";
    //private static final String PAUSE_CLOSE = RUTA_BASE + "Pause Menu Close.wav";
    private static final String ERROR = RUTA_BASE + "Error.wav";

    // Rutas de los sonidos que usan las demas clases.
    public static String getRutaBase() {
        return RUTA_BASE;
    }

    public static String getShield() {
        return SHIELD;
    }

    public static String getClank() {
        return CLANK;
    }

    public static String getDeath() {
        return DEATH;
    }

    public static String getHpLow() {
        return HP_LOW;
    }

    public static String getBump() {
        return BUMP;
    }

    public static String getGrassCut() {
        return GRASS_CUT;
    }

    public static String getSword1() {
        return SWORD_1;
    }

    public static String getSword2() {
        return SWORD_2;
    }

    public static String getEnemyHit() {
        return ENEMY_HIT;
    }

    public static String getEnemyKill() {
        return ENEMY_KILL;
    }

    public static String getSpikePush() {
        return SPIKE_PUSH;
    }

    public static String getStaffVireBeam() {
        return STAFF_VIRE_BEAM;
    }

    public static String getPairoddTeleport() {
        return PAIRODD_TELEPORT;
    }

    public static String getPoke1() {
        return POKE_1;
    }

    public static String getPoke2() {
        return POKE_2;
    }

    public static String getItemFoundImportant() {
        return ITEM_FOUND_IMPORTANT;
    }

    public static String getItemGet() {
        return ITEM_GET;
    }

    public static String getMenuSelect() {
        return MENU_SELECT;
    }

    public static String getMenuPick() {
        return MENU_PICK;
    }

    public static String getError() {
        return ERROR;
    }
}
