package com.jinryuu.dragonblockc;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.LazyValue;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.function.Supplier;

/** Materiais de armadura (valores aproximados). */
public enum ModArmorMaterials implements IArmorMaterial {
    DLOG("dlog", 15, new int[]{2, 5, 6, 2}, 12, 0.0f, () -> Ingredient.fromItems(ModItems.DLOG_INGOT.get())),
    LEHNORI("lehnori", 25, new int[]{3, 6, 7, 3}, 14, 1.0f, () -> Ingredient.fromItems(ModItems.LEHNORI_INGOT.get())),
    DNOMAI("dnomai", 40, new int[]{3, 8, 6, 3}, 16, 2.0f, () -> Ingredient.fromItems(ModItems.DNOMAI_INGOT.get()));

    private static final int[] BASE = {13, 15, 16, 11};
    private final String nome;
    private final int fator, encantamento;
    private final int[] protecao;
    private final float resistencia;
    private final LazyValue<Ingredient> reparo;

    ModArmorMaterials(String nome, int fator, int[] protecao, int encantamento, float resistencia, Supplier<Ingredient> reparo) {
        this.nome = nome; this.fator = fator; this.protecao = protecao; this.encantamento = encantamento;
        this.resistencia = resistencia; this.reparo = new LazyValue<>(reparo);
    }

    @Override public int getDurability(EquipmentSlotType slot) { return BASE[slot.getIndex()] * fator; }
    @Override public int getDamageReductionAmount(EquipmentSlotType slot) { return protecao[slot.getIndex()]; }
    @Override public int getEnchantability() { return encantamento; }
    @Override public SoundEvent getSoundEvent() { return SoundEvents.ITEM_ARMOR_EQUIP_IRON; }
    @Override public Ingredient getRepairMaterial() { return reparo.getValue(); }
    @OnlyIn(Dist.CLIENT)
    @Override public String getName() { return DragonBlockC.MODID + ":" + nome; }
    @Override public float getToughness() { return resistencia; }
}
