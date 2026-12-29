package ru.bouh.zombieplague2.entity.zombie;

/**
 * The 13 zombie kinds registered in 1.7.10 init/EntitiesZp.java (skin folder, skin count and
 * baseline attributes taken from the 1.7.10 entity classes).
 */
public enum ZpZombieKind {
    CITIZEN("citizen", 354, 20.0F, 3.0F, 0.23F, 5.0F, 1.0F, 100, 0),
    MINER("miner", 6, 35.0F, 4.0F, 0.21F, 12.5F, 1.05F, 32, 4),
    DROWNED("drowned", 5, 25.0F, 3.5F, 0.25F, 5.0F, 1.0F, 4, 2),
    STRONG("strong", 5, 100.0F, 6.0F, 0.20F, 7.0F, 1.30F, 6, 0),
    HUNTER("hunter", 4, 60.0F, 5.0F, 0.26F, 4.0F, 1.25F, 6, 0),
    TANK("tank", 4, 150.0F, 8.0F, 0.19F, 8.0F, 1.40F, 6, 0),
    MILITARY("military", 3, 45.0F, 4.5F, 0.23F, 6.0F, 1.05F, 6, 0),
    SPRINTER("sprinter", 4, 24.0F, 3.0F, 0.31F, 5.0F, 0.90F, 10, 0),
    SWAMP("swamp", 11, 35.0F, 3.5F, 0.20F, 6.0F, 1.0F, 6, 0),
    BURNED("burned", 2, 20.0F, 3.0F, 0.24F, 5.0F, 1.0F, 6, 0),
    WOLF("wolf", 4, 18.0F, 3.5F, 0.36F, 2.0F, 1.0F, 6, 3),
    HALLOWEEN("halloween", 1, 22.0F, 3.0F, 0.24F, 5.0F, 1.0F, 0, 0),
    NEW_YEAR("new_year", 1, 22.0F, 3.0F, 0.24F, 5.0F, 1.0F, 0, 0);

    public final String folder;
    public final int skins;
    public final float health;
    public final float damage;
    public final float speed;
    public final float mining;
    public final float scale;
    public final int weight;
    public final int minDay;

    ZpZombieKind(String folder, int skins, float health, float damage, float speed, float mining,
                 float scale, int weight, int minDay) {
        this.folder = folder;
        this.skins = skins;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.mining = mining;
        this.scale = scale;
        this.weight = weight;
        this.minDay = minDay;
    }
}
