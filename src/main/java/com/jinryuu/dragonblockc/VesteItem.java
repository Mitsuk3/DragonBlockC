package com.jinryuu.dragonblockc;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;

public class VesteItem extends RoupaItem implements Vestida {
    private final String veste;

    public VesteItem(IArmorMaterial m, EquipmentSlotType s, String veste, Properties p) { super(m, s, p); this.veste = veste; }

    @Override public String veste() { return veste; }
}
