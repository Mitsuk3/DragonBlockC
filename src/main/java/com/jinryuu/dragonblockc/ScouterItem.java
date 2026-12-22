package com.jinryuu.dragonblockc;

import net.minecraft.inventory.EquipmentSlotType;

/** Mostra o poder de luta de quem esta na mira. Niveis maiores enxergam mais longe e aguentam numeros maiores. */
public class ScouterItem extends RoupaItem {
    public static final int[] CORES = {0xFF4040, 0x4090FF, 0x40FF60, 0xFF80C0, 0xB060FF, 0xFFE040};
    public final int cor, nivel;

    public ScouterItem(String material, int cor, int nivel, Properties p) { super(new RoupaMaterial(material), EquipmentSlotType.HEAD, p); this.cor = cor; this.nivel = nivel; }

    public int alcance() { return nivel == 1 ? 24 : nivel == 2 ? 48 : 96; }
    public long maximo() { return nivel == 1 ? 9000 : nivel == 2 ? 1_000_000 : Long.MAX_VALUE; }
}
