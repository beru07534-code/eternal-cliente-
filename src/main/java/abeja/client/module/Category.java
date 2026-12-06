package abeja.client.module;

public enum Category {
    COMBAT("Combate"), MOVEMENT("Movimiento"), RENDER("Visual"), PLAYER("Jugador"), WORLD("Mundo"), MISC("Misc");

    public final String title;

    Category(String title) { this.title = title; }
}
