package com.jinryuu.dragonblockc;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Material "cosmetico": sem protecao nem durabilidade, so define a textura da roupa. */
public class RoupaMaterial implements IArmorMaterial {
    private final String nome;

    public RoupaMaterial(String nome) { this.nome = nome; }

    @Override public int getDurability(EquipmentSlotType slot) { return 0; }
    @Override public int getDamageReductionAmount(EquipmentSlotType slot) { return 0; }
    @Override public int getEnchantability() { return 0; }
    @Override public SoundEvent getSoundEvent() { return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairMaterial() { return Ingredient.EMPTY; }
    @OnlyIn(Dist.CLIENT)
    @Override public String getName() { return DragonBlockC.MODID + ":" + nome; }
    @Override public float getToughness() { return 0.0f; }
}
