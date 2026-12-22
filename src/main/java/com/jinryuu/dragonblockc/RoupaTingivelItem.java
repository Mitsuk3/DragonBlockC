package com.jinryuu.dragonblockc;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;

/** Roupa "colorivel": pode ser tingida com corantes (como armadura de couro). Branca por padrao. */
public class RoupaTingivelItem extends ArmorItem implements IDyeableArmorItem {
    public RoupaTingivelItem(IArmorMaterial material, EquipmentSlotType slot, Properties props) {
        super(material, slot, props);
    }

    @Override
    public int getColor(ItemStack stack) {
        CompoundNBT tag = stack.getChildTag("display");
        return tag != null && tag.contains("color", 99) ? tag.getInt("color") : 0xFFFFFF;
    }
}
