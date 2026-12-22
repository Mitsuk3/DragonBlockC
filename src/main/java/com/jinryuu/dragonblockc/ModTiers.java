package com.jinryuu.dragonblockc;

import net.minecraft.item.IItemTier;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.LazyValue;

import java.util.function.Supplier;

/** Materiais de ferramentas e armas (valores aproximados). */
public enum ModTiers implements IItemTier {
    DLOG(2, 250, 6.0f, 2.0f, 14, () -> Ingredient.fromItems(ModItems.DLOG_INGOT.get())),
    LEHNORI(2, 450, 7.0f, 2.5f, 16, () -> Ingredient.fromItems(ModItems.LEHNORI_INGOT.get())),
    DNOMAI(3, 1800, 9.0f, 4.0f, 18, () -> Ingredient.fromItems(ModItems.DNOMAI_INGOT.get())),
    MADEIRA_NOBRE(1, 260, 5.0f, 1.0f, 18, () -> Ingredient.fromTag(net.minecraft.tags.ItemTags.PLANKS)),
    KATANA(2, 600, 6.0f, 3.0f, 15, () -> Ingredient.fromItems(ModItems.DLOG_INGOT.get())),
    BRAVE(2, 1200, 6.0f, 3.5f, 15, () -> Ingredient.fromItems(ModItems.LEHNORI_INGOT.get())),
    Z_SWORD(3, 2000, 6.0f, 4.0f, 20, () -> Ingredient.fromItems(ModItems.DNOMAI_INGOT.get())),
    EVIL(2, 800, 6.0f, 3.0f, 12, () -> Ingredient.fromItems(ModItems.DLOG_INGOT.get())),
    DIMENSION(3, 2500, 6.0f, 5.0f, 20, () -> Ingredient.fromItems(ModItems.DNOMAI_INGOT.get())),
    BASTAO(2, 2000, 6.0f, 4.0f, 18, () -> Ingredient.fromItems(ModItems.KATCHIN_SHARD.get())),
    CLAVA(0, 200, 2.0f, 1.0f, 8, () -> Ingredient.fromItems(ModItems.STRONG_FABRIC.get()));

    private final int nivel, usos, encantamento;
    private final float eficiencia, dano;
    private final LazyValue<Ingredient> reparo;

    ModTiers(int nivel, int usos, float eficiencia, float dano, int encantamento, Supplier<Ingredient> reparo) {
        this.nivel = nivel; this.usos = usos; this.eficiencia = eficiencia; this.dano = dano;
        this.encantamento = encantamento; this.reparo = new LazyValue<>(reparo);
    }

    @Override public int getMaxUses() { return usos; }
    @Override public float getEfficiency() { return eficiencia; }
    @Override public float getAttackDamage() { return dano; }
    @Override public int getHarvestLevel() { return nivel; }
    @Override public int getEnchantability() { return encantamento; }
    @Override public Ingredient getRepairMaterial() { return reparo.getValue(); }
}
